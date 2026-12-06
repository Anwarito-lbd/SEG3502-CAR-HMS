package seg3102.carhms.application.dtos.queries

import seg3102.carhms.domain.member.valueobjects.SkillLevel
import seg3102.carhms.domain.trail.valueobjects.TrailSeason
import seg3102.carhms.domain.trail.valueobjects.TrailSurface

data class TrailViewDto(
    val id: String,
    val name: String,
    val difficulty: SkillLevel,
    val season: TrailSeason,
    val surface: TrailSurface,
    val hasParking: Boolean,
    val startLatitude: Double,
    val startLongitude: Double,
    val route: List<GeoPointDto>
)
