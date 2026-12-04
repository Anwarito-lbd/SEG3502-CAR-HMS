package seg3102.carhms.domain.reporting.facade

import seg3102.carhms.domain.reporting.entities.TrailUsageReport
import seg3102.carhms.domain.reporting.valueobjects.DateRange
import seg3102.carhms.domain.reporting.valueobjects.HikeUsageRecord

/** Façade du sous-domaine Rapports & Statistiques (UC12, hors réalisation au livrable 2). */
interface ReportingFacade {
    fun buildTrailUsageReport(trailId: String, period: DateRange, records: List<HikeUsageRecord>): TrailUsageReport
}
