package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.GeoPointDto
import seg3102.carhms.application.dtos.queries.TrailViewDto
import seg3102.carhms.application.services.TrailRouteCatalog
import seg3102.carhms.application.usecases.ListTrails
import seg3102.carhms.domain.trail.facade.TrailFacade

class ListTrailsImpl(
    private val trailFacade: TrailFacade,
    private val trailRouteCatalog: TrailRouteCatalog
) : ListTrails {
    override fun listTrails(): List<TrailViewDto> =
        trailFacade.listTrails().map { trail ->
            TrailViewDto(
                id = trail.id,
                name = trail.name,
                difficulty = trail.difficulty,
                season = trail.season,
                surface = trail.surface,
                hasParking = trail.hasParking,
                startLatitude = trail.startLocation.latitude,
                startLongitude = trail.startLocation.longitude,
                route = trailRouteCatalog.routeOf(trail.id).map { GeoPointDto(it.latitude, it.longitude) }
            )
        }
}
