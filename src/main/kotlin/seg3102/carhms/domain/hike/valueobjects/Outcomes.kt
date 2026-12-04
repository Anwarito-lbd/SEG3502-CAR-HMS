package seg3102.carhms.domain.hike.valueobjects

import seg3102.carhms.domain.hike.entities.Registration
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate

/** Résultat d'une inscription (objet-valeur). */
data class RegistrationOutcome(
    val registration: Registration,
    val waitlistPosition: Int?,
    val hikeBecameFull: Boolean
)

/** Résultat d'une annulation d'inscription (objet-valeur). */
data class SignUpCancellationOutcome(
    val cancelled: Registration,
    val promoted: Registration?,
    val hikeReopened: Boolean
)

/** Critères de recherche des randonnées ouvertes (objet-valeur). */
data class HikeSearchCriteria(
    val trailIds: Set<String>? = null,
    val date: LocalDate? = null,
    val difficulty: SkillLevel? = null,
    val hikerSkillLevel: SkillLevel? = null
)
