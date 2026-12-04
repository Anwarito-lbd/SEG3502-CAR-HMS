package seg3102.carhms.domain.identity.facade

import seg3102.carhms.domain.identity.repositories.UserAccountRepository
import seg3102.carhms.domain.identity.valueobjects.Role
import java.util.UUID

class IdentityFacadeImpl(private val userAccountRepository: UserAccountRepository) : IdentityFacade {
    override fun isAdministrator(userId: UUID): Boolean =
        userAccountRepository.find(userId)?.hasRole(Role.ADMINISTRATOR) == true
}
