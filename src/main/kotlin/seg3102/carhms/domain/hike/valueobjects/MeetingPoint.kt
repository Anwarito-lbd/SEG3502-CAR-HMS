package seg3102.carhms.domain.hike.valueobjects

/**
 * Point de rencontre choisi par l'organisateur (objet-valeur, WGS84).
 * Il appartient à l'agrégat Hike : le tracé du sentier reste une donnée du catalogue CCN.
 */
data class MeetingPoint(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0) {
            "Le point de rencontre est hors des coordonnées valides"
        }
    }
}
