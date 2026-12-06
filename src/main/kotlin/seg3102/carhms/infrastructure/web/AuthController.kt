package seg3102.carhms.infrastructure.web

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.dtos.queries.AccountViewDto
import seg3102.carhms.application.dtos.queries.RegisterHikerDto
import seg3102.carhms.application.usecases.AccountView
import seg3102.carhms.application.usecases.OpenAccount
import seg3102.carhms.application.usecases.RegisterHiker
import seg3102.carhms.application.usecases.SignIn
import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.identity.valueobjects.Role
import java.util.UUID

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val signIn: SignIn,
    private val registerHiker: RegisterHiker,
    private val openAccount: OpenAccount,
    private val accountView: AccountView,
    private val securityContextRepository: SecurityContextRepository
) {
    @PostMapping("/login")
    fun login(
        @RequestBody body: LoginRequest,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): AccountViewDto {
        val user = try {
            signIn.authenticate(body.email, body.password)
        } catch (ex: DomainException) {
            throw UnauthorizedException(ex.message ?: "Courriel ou mot de passe incorrect")
        }
        establish(user.id, user.roles, request, response)
        return accountView.me(user.id)
    }

    @PostMapping("/register")
    fun register(
        @RequestBody body: RegisterRequest,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): AccountViewDto {
        if (body.password.length < 8) {
            throw DomainException("Le mot de passe doit contenir au moins 8 caractères")
        }
        val hikerId = registerHiker.registerHiker(
            RegisterHikerDto(
                invitationCode = body.invitationCode.trim(),
                email = body.email.trim(),
                firstName = body.firstName.trim(),
                lastName = body.lastName.trim(),
                phone = body.phone.trim(),
                homeAddress = body.homeAddress.trim(),
                dateOfBirth = body.dateOfBirth,
                emergencyContactName = body.emergencyContactName.trim(),
                emergencyContactPhone = body.emergencyContactPhone.trim(),
                skillLevel = body.skillLevel,
                liabilityWaiverAccepted = body.liabilityWaiverAccepted,
                legalGuardianName = body.legalGuardianName?.trim()?.takeIf { it.isNotEmpty() }
            )
        )
        openAccount.openHikerAccount(hikerId, body.email, body.password)
        val user = signIn.authenticate(body.email, body.password)
        establish(user.id, user.roles, request, response)
        return accountView.me(user.id)
    }

    @PostMapping("/logout")
    fun logout(request: HttpServletRequest, response: HttpServletResponse): ResponseEntity<Map<String, String>> {
        request.getSession(false)?.invalidate()
        SecurityContextHolder.clearContext()
        val empty = SecurityContextHolder.createEmptyContext()
        securityContextRepository.saveContext(empty, request, response)
        return ResponseEntity.ok(mapOf("message" to "Session terminée"))
    }

    @GetMapping("/me")
    fun me(currentUser: CurrentUser): AccountViewDto = accountView.me(currentUser.id())

    private fun establish(
        userId: UUID,
        roles: Set<Role>,
        request: HttpServletRequest,
        response: HttpServletResponse
    ) {
        val authorities = roles.map { SimpleGrantedAuthority("ROLE_${it.name}") }
        val authentication = UsernamePasswordAuthenticationToken(userId.toString(), null, authorities)
        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = authentication
        SecurityContextHolder.setContext(context)
        request.getSession(true)
        securityContextRepository.saveContext(context, request, response)
    }
}

class UnauthorizedException(message: String) : RuntimeException(message)
