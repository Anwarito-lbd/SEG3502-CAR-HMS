package seg3102.carhms.infrastructure.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.filter.OncePerRequestFilter
import seg3102.carhms.domain.identity.repositories.UserAccountRepository
import java.util.UUID

/**
 * Recharge les rôles à chaque requête afin qu'une certification d'organisateur
 * prenne effet sans forcer une nouvelle connexion.
 */
class AccountAuthorityReloadFilter(
    private val accounts: UserAccountRepository
) : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authentication = SecurityContextHolder.getContext().authentication
        if (authentication != null &&
            authentication.isAuthenticated &&
            authentication !is AnonymousAuthenticationToken
        ) {
            val accountId = runCatching { UUID.fromString(authentication.name) }.getOrNull()
            val account = accountId?.let { accounts.find(it) }
            if (account == null || !account.enabled) {
                request.getSession(false)?.invalidate()
                SecurityContextHolder.clearContext()
            } else {
                val authorities = account.roles.map { SimpleGrantedAuthority("ROLE_${it.name}") }
                SecurityContextHolder.getContext().authentication =
                    UsernamePasswordAuthenticationToken(account.id.toString(), null, authorities)
            }
        }
        filterChain.doFilter(request, response)
    }
}
