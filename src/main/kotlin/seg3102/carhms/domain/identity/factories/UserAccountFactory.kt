package seg3102.carhms.domain.identity.factories

import seg3102.carhms.domain.identity.entities.UserAccount
import seg3102.carhms.domain.identity.valueobjects.PasswordHash
import seg3102.carhms.domain.identity.valueobjects.Role
import java.util.UUID

interface UserAccountFactory {
    fun createUserAccount(id: UUID, email: String, passwordHash: PasswordHash, roles: Set<Role>): UserAccount
}
