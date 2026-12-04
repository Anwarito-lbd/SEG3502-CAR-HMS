package seg3102.carhms.domain.hike.valueobjects

/** Statut d'une randonnée (objet-valeur). */
enum class HikeStatus {
    OPEN,
    FULL,
    CLOSED,
    CANCELLED,
    COMPLETED
}

/** Statut d'une inscription (objet-valeur). WAITLIST_EXPIRED : liste d'attente close à la fermeture. */
enum class RegistrationStatus {
    CONFIRMED,
    WAITLISTED,
    CANCELLED,
    WAITLIST_EXPIRED
}
