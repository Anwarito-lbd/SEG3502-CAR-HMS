package seg3102.carhms.domain.notification.valueobjects

/** Condition météo prévue (objet-valeur). */
enum class WeatherCondition(val isPrecipitation: Boolean) {
    CLEAR(false),
    CLOUDY(false),
    RAIN(true),
    SNOW(true),
    STORM(true)
}

/** Prévision météo au point de départ pour la date de la randonnée (objet-valeur). */
data class WeatherForecast(
    val condition: WeatherCondition,
    val summary: String
) {
    val requiresWarning: Boolean get() = condition.isPrecipitation
}

/** Courriel composé, prêt à être remis au service de courriel (objet-valeur). */
data class EmailMessage(
    val subject: String,
    val body: String,
    val includesWeatherWarning: Boolean = false
)

/** Informations d'une randonnée nécessaires au rappel J-1 (objet-valeur). */
data class ReminderDetails(
    val hikeTitle: String,
    val startDateTime: java.time.LocalDateTime,
    val trailName: String,
    val meetingPoint: String
)
