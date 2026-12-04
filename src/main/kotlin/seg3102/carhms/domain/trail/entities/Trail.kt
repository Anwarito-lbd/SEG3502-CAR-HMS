package seg3102.carhms.domain.trail.entities

import seg3102.carhms.domain.member.valueobjects.SkillLevel
import seg3102.carhms.domain.trail.valueobjects.GeoPoint
import seg3102.carhms.domain.trail.valueobjects.TrailSeason
import seg3102.carhms.domain.trail.valueobjects.TrailSector
import seg3102.carhms.domain.trail.valueobjects.TrailSurface
import seg3102.carhms.domain.trail.valueobjects.TrailType
import java.time.LocalDate

/**
 * Sentier de la CCN : racine de l'agrégat Trail (copie locale en lecture seule du catalogue CCN).
 * Identifié par l'identifiant CCN (chaîne).
 */
class Trail(
    val id: String,
    val name: String,
    val type: TrailType,
    val surface: TrailSurface,
    val difficulty: SkillLevel,
    val season: TrailSeason,
    val sector: TrailSector,
    val hasParking: Boolean,
    val startLocation: GeoPoint,
    val isHikingPermitted: Boolean = true
) {
    /** Vrai si le club peut y tenir une randonnée à cette date (randonnée permise + saison). */
    fun isOpenForHikingOn(date: LocalDate): Boolean = isHikingPermitted && season.includes(date)
}
