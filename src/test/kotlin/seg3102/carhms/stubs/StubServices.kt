package seg3102.carhms.stubs

import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.services.WeatherService
import seg3102.carhms.application.services.WeatherServiceUnavailableException
import seg3102.carhms.domain.common.DomainEvent
import seg3102.carhms.domain.notification.valueobjects.WeatherCondition
import seg3102.carhms.domain.notification.valueobjects.WeatherForecast
import seg3102.carhms.domain.trail.valueobjects.GeoPoint
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** Stub de l'émetteur d'événements : enregistre les événements émis pour les vérifications. */
class StubDomainEventEmitter : DomainEventEmitter {
    val events = mutableListOf<DomainEvent>()
    override fun emit(event: DomainEvent) { events.add(event) }
    inline fun <reified T : DomainEvent> eventsOf(): List<T> = events.filterIsInstance<T>()
}

data class SentEmail(val to: String, val subject: String, val body: String)

/** Stub du service de courriel : conserve les courriels « envoyés ». */
class StubEmailService : EmailService {
    val sent = mutableListOf<SentEmail>()
    override fun send(to: String, subject: String, body: String) { sent.add(SentEmail(to, subject, body)) }
    fun sentTo(email: String): List<SentEmail> = sent.filter { it.to == email }
}

/** Stub du service météo : prévision configurable ou panne simulée. */
class StubWeatherService : WeatherService {
    var forecast: WeatherForecast = WeatherForecast(WeatherCondition.CLEAR, "Ensoleillé")
    var unavailable: Boolean = false
    override fun forecast(location: GeoPoint, date: LocalDate): WeatherForecast {
        if (unavailable) throw WeatherServiceUnavailableException("Erreur réseau (stub)")
        return forecast
    }
}

/** Horloge contrôlable par les définitions d'étapes (fuseau America/Toronto). */
class MutableClock(private var current: Instant = Instant.now(), private val zoneId: ZoneId = ZONE) : Clock() {
    override fun getZone(): ZoneId = zoneId
    override fun withZone(zone: ZoneId): Clock = MutableClock(current, zone)
    override fun instant(): Instant = current
    fun setTo(dateTime: LocalDateTime) { current = dateTime.atZone(zoneId).toInstant() }

    companion object {
        val ZONE: ZoneId = ZoneId.of("America/Toronto")
    }
}
