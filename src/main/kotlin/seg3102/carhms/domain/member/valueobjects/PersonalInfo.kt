package seg3102.carhms.domain.member.valueobjects

/** Coordonnées personnelles modifiables d'un randonneur (objet-valeur). */
data class PersonalInfo(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val homeAddress: String
) {
    val fullName: String get() = "$firstName $lastName"
}
