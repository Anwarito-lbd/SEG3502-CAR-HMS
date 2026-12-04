package seg3102.carhms.domain.identity.valueobjects

/** Rôle applicatif (objet-valeur). */
enum class Role { HIKER, ORGANIZER, ADMINISTRATOR }

/** Empreinte cryptographique d'un mot de passe (objet-valeur ; jamais le mot de passe en clair). */
data class PasswordHash(val value: String) {
    override fun toString(): String = "PasswordHash(***)"
}
