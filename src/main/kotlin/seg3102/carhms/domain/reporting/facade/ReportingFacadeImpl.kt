package seg3102.carhms.domain.reporting.facade

import seg3102.carhms.domain.reporting.entities.TrailUsageReport
import seg3102.carhms.domain.reporting.services.TrailUsageCalculator
import seg3102.carhms.domain.reporting.valueobjects.DateRange
import seg3102.carhms.domain.reporting.valueobjects.HikeUsageRecord
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

class ReportingFacadeImpl(
    private val clock: Clock,
    private val calculator: TrailUsageCalculator = TrailUsageCalculator()
) : ReportingFacade {
    override fun buildTrailUsageReport(
        trailId: String,
        period: DateRange,
        records: List<HikeUsageRecord>
    ): TrailUsageReport = TrailUsageReport(
        UUID.randomUUID(), trailId, period, calculator.compute(period, records), LocalDateTime.now(clock)
    )
}
