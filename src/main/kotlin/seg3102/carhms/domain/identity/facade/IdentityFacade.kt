package seg3102.carhms.domain.identity.facade

import seg3102.carhms.domain.identity.entities.UserAccount
import seg3102.carhms.domain.identity.valueobjects.PasswordHash
import seg3102.carhms.domain.identity.valueobjects.Role
import java.util.UUID

/** Façade du sous-domaine Authentification & Sécurité (contrôle des rôles). */
interface IdentityFacade {
    fun isAdministrator(userId: UUID): Boolean
    fun findAccount(userId: UUID): UserAccount?
    fun findAccountByEmail(email: String): UserAccount?
    fun openAccount(id: UUID, email: String, passwordHash: PasswordHash, roles: Set<Role>)
    fun grantRole(userId: UUID, role: Role)
}
