package seg3102.carhms.domain.reporting.services

import seg3102.carhms.domain.reporting.valueobjects.DateRange
import seg3102.carhms.domain.reporting.valueobjects.HikeUsageRecord
import seg3102.carhms.domain.reporting.valueobjects.UsageMetrics

/** Service de domaine : agrégation des indicateurs d'utilisation d'un sentier. */
class TrailUsageCalculator {
    fun compute(period: DateRange, records: List<HikeUsageRecord>): UsageMetrics {
        val inPeriod = records.filter { period.contains(it.date) }
        return UsageMetrics(
            plannedHikes = inPeriod.size,
            totalParticipants = inPeriod.filterNot { it.cancelled }.sumOf { it.participants },
            cancelledHikes = inPeriod.count { it.cancelled }
        )
    }
}
