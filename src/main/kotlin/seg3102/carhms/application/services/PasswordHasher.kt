package seg3102.carhms.application.services

import seg3102.carhms.domain.identity.valueobjects.PasswordHash

/** Empreinte des mots de passe. L'algorithme est fourni par l'infrastructure. */
interface PasswordHasher {
    fun hash(rawPassword: String): PasswordHash
    fun matches(rawPassword: String, hash: PasswordHash): Boolean
}
