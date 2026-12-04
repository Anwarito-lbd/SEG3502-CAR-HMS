package seg3102.carhms.domain.member.valueobjects

import seg3102.carhms.domain.common.DomainException

/** Contact d'urgence (objet-valeur immuable, remplacé en bloc). */
data class EmergencyContact(
    val name: String,
    val phone: String
) {
    init {
        if (name.isBlank() || phone.isBlank()) {
            throw DomainException("Le contact d'urgence doit avoir un nom et un téléphone")
        }
    }
}
