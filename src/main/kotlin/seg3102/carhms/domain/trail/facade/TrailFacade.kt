package seg3102.carhms.domain.trail.facade

import seg3102.carhms.domain.trail.entities.Trail

/** Façade du sous-domaine Intégration des sentiers CCN. */
interface TrailFacade {
    fun getTrail(trailId: String): Trail
    fun findTrailIdsByName(name: String): Set<String>
    fun listTrails(): List<Trail>
}
