package seg3102.carhms.application.dtos.queries

import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.util.UUID

data class BrowseHikesQueryDto(
    val trailName: String? = null,
    val date: LocalDate? = null,
    val difficulty: SkillLevel? = null,
    val connectedHikerId: UUID? = null
)
