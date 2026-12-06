package seg3102.carhms.infrastructure.external

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import seg3102.carhms.application.services.WeatherService
import seg3102.carhms.application.services.WeatherServiceUnavailableException
import seg3102.carhms.domain.notification.valueobjects.WeatherCondition
import seg3102.carhms.domain.notification.valueobjects.WeatherForecast
import seg3102.carhms.domain.trail.valueobjects.GeoPoint
import java.net.URI
import java.time.Duration
import java.time.LocalDate
import java.util.Locale

/**
 * Prévisions Open-Meteo. [baseUrl] est modifiable au runtime pour la démonstration
 * d'une panne (une adresse injoignable) sans redéployer l'application.
 */
@Component
class OpenMeteoWeatherService(
    @Value("\${carhms.weather.base-url}") initialBaseUrl: String
) : WeatherService {
    val defaultBaseUrl: String = initialBaseUrl.trim()

    @Volatile
    var baseUrl: String = defaultBaseUrl

    private val client: RestClient = RestClient.builder()
        .requestFactory(
            SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(Duration.ofSeconds(4))
                setReadTimeout(Duration.ofSeconds(4))
            }
        )
        .build()

    override fun forecast(location: GeoPoint, date: LocalDate): WeatherForecast {
        try {
            val uri = URI.create(requestUrl(location, date))
            val body = client.get().uri(uri).retrieve().body(JsonNode::class.java)
                ?: throw WeatherServiceUnavailableException("Réponse météo vide")
            return interpret(body, date)
        } catch (ex: WeatherServiceUnavailableException) {
            throw ex
        } catch (ex: Exception) {
            throw WeatherServiceUnavailableException("Service météo indisponible : ${ex.message}")
        }
    }

    private fun requestUrl(location: GeoPoint, date: LocalDate): String {
        val root = baseUrl.trim().trimEnd('?').substringBefore('?')
        return root +
            "?latitude=${location.latitude}" +
            "&longitude=${location.longitude}" +
            "&daily=weather_code,precipitation_sum" +
            "&timezone=America%2FToronto" +
            "&start_date=$date&end_date=$date"
    }

    private fun interpret(body: JsonNode, date: LocalDate): WeatherForecast {
        val daily = body.path("daily")
        val times = daily.path("time")
        val codes = daily.path("weather_code")
        val precipitation = daily.path("precipitation_sum")
        if (!times.isArray || times.size() == 0 || !codes.isArray || codes.size() == 0) {
            throw WeatherServiceUnavailableException("Prévision absente pour le $date")
        }
        val code = codes.get(0).asInt()
        val rainMm = if (precipitation.isArray && precipitation.size() > 0) precipitation.get(0).asDouble() else 0.0
        val condition = conditionOf(code)
        val summary = summaryOf(condition, rainMm)
        return WeatherForecast(condition, summary)
    }

    private fun conditionOf(code: Int): WeatherCondition = when (code) {
        0 -> WeatherCondition.CLEAR
        1, 2, 3, 45, 48 -> WeatherCondition.CLOUDY
        in 51..67, in 80..82 -> WeatherCondition.RAIN
        in 71..77, in 85..86 -> WeatherCondition.SNOW
        in 95..99 -> WeatherCondition.STORM
        else -> WeatherCondition.CLOUDY
    }

    private fun summaryOf(condition: WeatherCondition, rainMm: Double): String {
        val amount = "%.1f".format(Locale.ROOT, rainMm)
        return when (condition) {
            WeatherCondition.CLEAR -> "Ciel dégagé"
            WeatherCondition.CLOUDY -> "Nuageux"
            WeatherCondition.RAIN -> "Pluie prévue ($amount mm)"
            WeatherCondition.SNOW -> "Neige prévue ($amount mm)"
            WeatherCondition.STORM -> "Orage prévu ($amount mm)"
        }
    }
}
