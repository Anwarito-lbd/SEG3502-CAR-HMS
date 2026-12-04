package seg3102.carhms.domain.identity.repositories

import seg3102.carhms.domain.identity.entities.UserAccount
import java.util.UUID

interface UserAccountRepository {
    fun find(id: UUID): UserAccount?
    fun findByEmail(email: String): UserAccount?
    fun save(account: UserAccount): UserAccount
}
