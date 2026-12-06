package seg3102.carhms.domain.identity.facade

import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.common.EntityNotFoundException
import seg3102.carhms.domain.identity.entities.UserAccount
import seg3102.carhms.domain.identity.factories.UserAccountFactory
import seg3102.carhms.domain.identity.repositories.UserAccountRepository
import seg3102.carhms.domain.identity.valueobjects.PasswordHash
import seg3102.carhms.domain.identity.valueobjects.Role
import java.util.UUID

class IdentityFacadeImpl(
    private val userAccountRepository: UserAccountRepository,
    private val userAccountFactory: UserAccountFactory
) : IdentityFacade {
    override fun isAdministrator(userId: UUID): Boolean =
        userAccountRepository.find(userId)?.hasRole(Role.ADMINISTRATOR) == true

    override fun findAccount(userId: UUID): UserAccount? = userAccountRepository.find(userId)

    override fun findAccountByEmail(email: String): UserAccount? = userAccountRepository.findByEmail(email)

    override fun openAccount(id: UUID, email: String, passwordHash: PasswordHash, roles: Set<Role>) {
        if (userAccountRepository.find(id) != null || userAccountRepository.findByEmail(email) != null) {
            throw DomainException("Un compte existe déjà pour ce membre")
        }
        userAccountRepository.save(userAccountFactory.createUserAccount(id, email, passwordHash, roles))
    }

    override fun grantRole(userId: UUID, role: Role) {
        val account = userAccountRepository.find(userId)
            ?: throw EntityNotFoundException("Compte introuvable : $userId")
        account.grant(role)
        userAccountRepository.save(account)
    }
}
