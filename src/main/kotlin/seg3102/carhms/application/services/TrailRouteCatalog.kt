package seg3102.carhms.application.services

import seg3102.carhms.domain.trail.valueobjects.GeoPoint

/**
 * Tracé publié d'un sentier. L'adaptateur (réplique CCN) vit dans l'infrastructure :
 * le domaine ne connaît pas le fournisseur de données géographiques.
 */
interface TrailRouteCatalog {
    fun routeOf(trailId: String): List<GeoPoint>
}
