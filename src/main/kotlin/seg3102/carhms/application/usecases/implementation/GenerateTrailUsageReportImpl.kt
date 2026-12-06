package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.TrailUsageReportDto
import seg3102.carhms.application.dtos.queries.TrailUsageReportQuery
import seg3102.carhms.application.usecases.GenerateTrailUsageReport
import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.identity.facade.IdentityFacade
import seg3102.carhms.domain.reporting.facade.ReportingFacade
import seg3102.carhms.domain.reporting.valueobjects.DateRange
import seg3102.carhms.domain.reporting.valueobjects.HikeUsageRecord
import seg3102.carhms.domain.trail.facade.TrailFacade

class GenerateTrailUsageReportImpl(
    private val hikeFacade: HikeFacade,
    private val trailFacade: TrailFacade,
    private val reportingFacade: ReportingFacade,
    private val identityFacade: IdentityFacade
) : GenerateTrailUsageReport {
    override fun generate(query: TrailUsageReportQuery): TrailUsageReportDto {
        if (!identityFacade.isAdministrator(query.requestedBy)) {
            throw DomainException("Opération réservée aux administrateurs du club")
        }
        val trail = trailFacade.getTrail(query.trailId)
        val period = DateRange(query.periodStart, query.periodEnd)
        val records = hikeFacade.findAll()
            .filter { it.trailId == trail.id }
            .map { hike ->
                HikeUsageRecord(
                    hikeId = hike.id,
                    date = hike.schedule.startDateTime.toLocalDate(),
                    cancelled = hike.status == HikeStatus.CANCELLED,
                    participants = hike.confirmedRegistrations().size
                )
            }
        val report = reportingFacade.buildTrailUsageReport(trail.id, period, records)
        return TrailUsageReportDto(
            trailId = trail.id,
            trailName = trail.name,
            periodStart = period.start,
            periodEnd = period.end,
            plannedHikes = report.metrics.plannedHikes,
            totalParticipants = report.metrics.totalParticipants,
            cancelledHikes = report.metrics.cancelledHikes,
            generatedAt = report.generatedAt
        )
    }
}
