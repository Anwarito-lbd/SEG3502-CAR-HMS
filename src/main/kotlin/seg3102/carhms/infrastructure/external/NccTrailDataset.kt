package seg3102.carhms.infrastructure.external

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.TrailRouteCatalog
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import seg3102.carhms.domain.trail.valueobjects.GeoPoint
import seg3102.carhms.domain.trail.valueobjects.TrailSeason
import seg3102.carhms.domain.trail.valueobjects.TrailSurface

/**
 * Réplique locale de sentiers du parc de la Gatineau extraite de la couche publique
 * « Paths and Trails » de la Commission de la capitale nationale.
 *
 * Source : https://services2.arcgis.com/WLyMuW006nKOfa5Z/arcgis/rest/services/NCC_Paths_and_Trails/FeatureServer/1
 * Jeu commité : classpath:ncc/gatineau-trails.geojson (géométries simplifiées, WGS84, relevé le 2026-12-06).
 */
@Component
class NccTrailDataset(mapper: ObjectMapper) {
    val trails: List<NccTrail> = load(mapper)

    private fun load(mapper: ObjectMapper): List<NccTrail> {
        val stream = javaClass.classLoader.getResourceAsStream(RESOURCE)
            ?: error("Jeu de sentiers CCN introuvable : $RESOURCE")
        val root = stream.use { mapper.readTree(it) }
        return root.path("features").mapNotNull { feature ->
            val props = feature.path("properties")
            val official = props.path("nccNameFr").asText("").trim()
            val id = IDENTIFIERS[official] ?: return@mapNotNull null
            val coordinates = feature.path("geometry").path("coordinates")
            val route = mutableListOf<GeoPoint>()
            coordinates.forEach { pair ->
                if (pair.size() >= 2) {
                    route.add(GeoPoint(pair.get(1).asDouble(), pair.get(0).asDouble()))
                }
            }
            if (route.isEmpty()) return@mapNotNull null
            NccTrail(
                id = id,
                name = DISPLAY_NAMES[official] ?: official,
                officialName = official,
                difficulty = difficulty(props.path("difficulty").asText("")),
                season = season(props.path("season").asText("")),
                surface = surface(props.path("surface").asText("")),
                hasParking = props.path("parking").asText("").equals("Y", ignoreCase = true),
                start = route.first(),
                route = route
            )
        }
    }

    private fun difficulty(raw: String): SkillLevel = when (raw.substringBefore(" /").trim().lowercase()) {
        "easy" -> SkillLevel.BEGINNER
        "difficult" -> SkillLevel.ADVANCED
        "most difficult" -> SkillLevel.EXPERT
        else -> SkillLevel.INTERMEDIATE
    }

    private fun season(raw: String): TrailSeason = when {
        raw.contains("Winter", ignoreCase = true) && !raw.contains("Year", ignoreCase = true) -> TrailSeason.WINTER
        raw.contains("Summer", ignoreCase = true) && !raw.contains("Year", ignoreCase = true) -> TrailSeason.SUMMER
        else -> TrailSeason.ALL_YEAR
    }

    private fun surface(raw: String): TrailSurface = when {
        raw.contains("Gravel", ignoreCase = true) -> TrailSurface.GRAVEL
        raw.contains("Asphalt", ignoreCase = true) ||
            raw.contains("Chipseal", ignoreCase = true) ||
            raw.contains("Concrete", ignoreCase = true) -> TrailSurface.ASPHALT
        raw.contains("Stonedust", ignoreCase = true) -> TrailSurface.STONE_DUST
        else -> TrailSurface.DIRT
    }

    companion object {
        const val RESOURCE = "ncc/gatineau-trails.geojson"
        const val SOURCE_URL =
            "https://services2.arcgis.com/WLyMuW006nKOfa5Z/arcgis/rest/services/NCC_Paths_and_Trails/FeatureServer/1"

        private val IDENTIFIERS = mapOf(
            "Des Loups" to "ncc-des-loups",
            "Mont King" to "ncc-mont-king",
            "Lac Pink" to "ncc-lac-pink",
            "La chute de Luskville" to "ncc-chute-luskville",
            "Sentier de la caverne Lusk" to "ncc-caverne-lusk",
            "Belvédère Champlain" to "ncc-belvedere-champlain",
            "Sentier du Ruisseau-Leamy" to "ncc-ruisseau-leamy",
            "Lauriault" to "ncc-lauriault"
        )

        private val DISPLAY_NAMES = mapOf(
            "Des Loups" to "Sentier des Loups",
            "Mont King" to "Sentier du Mont King",
            "Lac Pink" to "Sentier du Lac Pink",
            "Lauriault" to "Sentier Lauriault"
        )
    }
}

class NccTrail(
    val id: String,
    val name: String,
    val officialName: String,
    val difficulty: SkillLevel,
    val season: TrailSeason,
    val surface: TrailSurface,
    val hasParking: Boolean,
    val start: GeoPoint,
    val route: List<GeoPoint>
)

@Component
class NccTrailRouteCatalog(private val dataset: NccTrailDataset) : TrailRouteCatalog {
    override fun routeOf(trailId: String): List<GeoPoint> =
        dataset.trails.firstOrNull { it.id == trailId }?.route ?: emptyList()
}
