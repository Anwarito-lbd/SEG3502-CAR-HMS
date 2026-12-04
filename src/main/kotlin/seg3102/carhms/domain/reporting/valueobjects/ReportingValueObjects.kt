package seg3102.carhms.domain.reporting.valueobjects

import seg3102.carhms.domain.common.DomainException
import java.time.LocalDate
import java.util.UUID

/** Période d'analyse inclusive (objet-valeur). */
data class DateRange(val start: LocalDate, val end: LocalDate) {
    init {
        if (end.isBefore(start)) throw DomainException("La fin de la période précède son début")
    }

    fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(end)
}

/** Indicateurs calculés pour un sentier (objet-valeur). */
data class UsageMetrics(
    val plannedHikes: Int,
    val totalParticipants: Int,
    val cancelledHikes: Int
)

/** Donnée d'entrée d'une randonnée pour le calcul du rapport (objet-valeur). */
data class HikeUsageRecord(
    val hikeId: UUID,
    val date: LocalDate,
    val cancelled: Boolean,
    val participants: Int
)
