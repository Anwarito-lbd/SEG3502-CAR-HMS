package seg3102.carhms.application.services

import seg3102.carhms.domain.notification.valueobjects.WeatherForecast
import seg3102.carhms.domain.trail.valueobjects.GeoPoint
import java.time.LocalDate

/**
 * Service météorologique externe. Peut lever [WeatherServiceUnavailableException]
 * lorsque l'API externe est indisponible.
 */
interface WeatherService {
    fun forecast(location: GeoPoint, date: LocalDate): WeatherForecast
}

class WeatherServiceUnavailableException(message: String) : RuntimeException(message)
