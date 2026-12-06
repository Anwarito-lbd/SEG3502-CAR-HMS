package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.services.PasswordHasher
import seg3102.carhms.application.usecases.OpenAccount
import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.identity.facade.IdentityFacade
import seg3102.carhms.domain.identity.valueobjects.Role
import java.util.UUID

class OpenAccountImpl(
    private val identityFacade: IdentityFacade,
    private val passwordHasher: PasswordHasher
) : OpenAccount {
    override fun openHikerAccount(hikerId: UUID, email: String, rawPassword: String) {
        if (rawPassword.length < MIN_PASSWORD) {
            throw DomainException("Le mot de passe doit contenir au moins $MIN_PASSWORD caractères")
        }
        identityFacade.openAccount(
            hikerId,
            email.trim().lowercase(),
            passwordHasher.hash(rawPassword),
            setOf(Role.HIKER)
        )
    }

    override fun grantOrganizer(hikerId: UUID) {
        identityFacade.grantRole(hikerId, Role.ORGANIZER)
    }

    companion object {
        const val MIN_PASSWORD = 8
    }
}
