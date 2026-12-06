package seg3102.carhms.application.usecases

import seg3102.carhms.domain.identity.valueobjects.Role
import java.util.UUID

data class SignedInUser(
    val id: UUID,
    val email: String,
    val roles: Set<Role>
)

/** UC10 Se connecter. La session elle-même est établie par l'adaptateur de sécurité. */
interface SignIn {
    fun authenticate(email: String, password: String): SignedInUser
}
