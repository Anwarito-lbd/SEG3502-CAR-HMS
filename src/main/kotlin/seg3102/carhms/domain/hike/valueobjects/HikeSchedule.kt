package seg3102.carhms.domain.hike.valueobjects

import seg3102.carhms.domain.common.DomainException
import java.time.Duration
import java.time.LocalDateTime

/**
 * Horaire d'une randonnée (objet-valeur) : début, durée prévue et date limite d'inscription.
 * Invariants : durée > 0, date limite au plus tard au début et au plus 2 semaines avant.
 */
data class HikeSchedule(
    val startDateTime: LocalDateTime,
    val plannedDurationMinutes: Int,
    val registrationDeadline: LocalDateTime
) {
    init {
        if (plannedDurationMinutes <= 0) throw DomainException("La durée prévue doit être positive")
        if (registrationDeadline.isAfter(startDateTime)) {
            throw DomainException("La date limite d'inscription doit précéder le début de la randonnée")
        }
        if (Duration.between(registrationDeadline, startDateTime) > MAX_DEADLINE_GAP) {
            throw DomainException("La date limite d'inscription précède la randonnée de plus de 2 semaines")
        }
    }

    val endDateTime: LocalDateTime get() = startDateTime.plusMinutes(plannedDurationMinutes.toLong())

    fun isDeadlinePassed(now: LocalDateTime): Boolean = now.isAfter(registrationDeadline)

    companion object {
        val MAX_DEADLINE_GAP: Duration = Duration.ofDays(14)
    }
}
