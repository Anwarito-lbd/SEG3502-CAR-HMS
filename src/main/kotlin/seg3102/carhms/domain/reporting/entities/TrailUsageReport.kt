package seg3102.carhms.domain.reporting.entities

import seg3102.carhms.domain.reporting.valueobjects.DateRange
import seg3102.carhms.domain.reporting.valueobjects.UsageMetrics
import java.time.LocalDateTime
import java.util.UUID

/** Rapport d'utilisation d'un sentier (entité de lecture, racine de son agrégat). */
class TrailUsageReport(
    val id: UUID,
    val trailId: String,
    val period: DateRange,
    val metrics: UsageMetrics,
    val generatedAt: LocalDateTime
)
