package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.services.PasswordHasher
import seg3102.carhms.application.usecases.SignIn
import seg3102.carhms.application.usecases.SignedInUser
import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.identity.facade.IdentityFacade

class SignInImpl(
    private val identityFacade: IdentityFacade,
    private val passwordHasher: PasswordHasher
) : SignIn {
    override fun authenticate(email: String, password: String): SignedInUser {
        val account = identityFacade.findAccountByEmail(email.trim())
        if (account == null || !account.enabled || !passwordHasher.matches(password, account.passwordHash)) {
            throw DomainException("Courriel ou mot de passe incorrect")
        }
        return SignedInUser(account.id, account.email, account.roles)
    }
}
