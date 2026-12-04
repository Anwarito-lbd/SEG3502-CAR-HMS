package seg3102.carhms.domain.trail.factories

import seg3102.carhms.domain.member.valueobjects.SkillLevel
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.valueobjects.GeoPoint
import seg3102.carhms.domain.trail.valueobjects.TrailSeason
import seg3102.carhms.domain.trail.valueobjects.TrailSector
import seg3102.carhms.domain.trail.valueobjects.TrailSurface
import seg3102.carhms.domain.trail.valueobjects.TrailType

/** Fabrique des sentiers, utilisée lors de la synchronisation du cache local CCN. */
interface TrailFactory {
    fun createTrail(
        nccId: String,
        name: String,
        type: TrailType,
        surface: TrailSurface,
        difficulty: SkillLevel,
        season: TrailSeason,
        sector: TrailSector,
        hasParking: Boolean,
        startLocation: GeoPoint,
        isHikingPermitted: Boolean
    ): Trail
}
