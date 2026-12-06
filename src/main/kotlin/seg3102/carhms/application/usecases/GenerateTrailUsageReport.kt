package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.TrailUsageReportDto
import seg3102.carhms.application.dtos.queries.TrailUsageReportQuery

/** UC12 Générer un rapport d'utilisation des sentiers. */
interface GenerateTrailUsageReport {
    fun generate(query: TrailUsageReportQuery): TrailUsageReportDto
}
