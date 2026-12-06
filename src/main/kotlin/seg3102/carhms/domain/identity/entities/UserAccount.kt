package seg3102.carhms.domain.identity.entities

import seg3102.carhms.domain.identity.valueobjects.PasswordHash
import seg3102.carhms.domain.identity.valueobjects.Role
import java.util.UUID

/**
 * Compte utilisateur : racine de l'agrégat UserAccount.
 * Hypothèse : pour un membre, l'id du compte est le même que l'id du randonneur (Hiker).
 */
class UserAccount(
    val id: UUID,
    val email: String,
    val passwordHash: PasswordHash,
    roles: Set<Role>
) {
    var roles: Set<Role> = roles
        private set
    var enabled: Boolean = true
        private set

    init {
        require(roles.isNotEmpty()) { "Un compte utilisateur doit avoir au moins un rôle" }
    }

    fun hasRole(role: Role): Boolean = enabled && role in roles

    fun grant(role: Role) { roles = roles + role }
}
