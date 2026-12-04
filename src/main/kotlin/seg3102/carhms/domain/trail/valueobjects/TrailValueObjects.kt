package seg3102.carhms.domain.trail.valueobjects

import java.time.LocalDate
import java.time.Month

/** Type de sentier selon la CCN (objet-valeur). */
enum class TrailType { TRAIL, MULTI_USE_PATH }

/** Type de surface (objet-valeur). */
enum class TrailSurface { GRAVEL, DIRT, STONE_DUST, ASPHALT }

/** Secteur de la CCN (objet-valeur). */
enum class TrailSector { GATINEAU_PARK, GREENBELT, URBAN_LANDS }

/**
 * Saison d'ouverture officielle (objet-valeur).
 * Hypothèse : SUMMER = 1er mai au 31 octobre ; WINTER = 1er décembre au 31 mars.
 */
enum class TrailSeason(private val months: Set<Month>) {
    ALL_YEAR(Month.entries.toSet()),
    SUMMER(setOf(Month.MAY, Month.JUNE, Month.JULY, Month.AUGUST, Month.SEPTEMBER, Month.OCTOBER)),
    WINTER(setOf(Month.DECEMBER, Month.JANUARY, Month.FEBRUARY, Month.MARCH));

    fun includes(date: LocalDate): Boolean = date.month in months
}

/** Coordonnées géographiques WGS84 du point de départ (objet-valeur). */
data class GeoPoint(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0) { "Coordonnées invalides" }
    }

    override fun toString(): String = "%.5f, %.5f".format(java.util.Locale.ROOT, latitude, longitude)
}
