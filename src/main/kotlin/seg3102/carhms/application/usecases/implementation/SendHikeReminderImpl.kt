package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.ReminderResultDto
import seg3102.carhms.application.dtos.queries.SendHikeReminderDto
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.services.WeatherService
import seg3102.carhms.application.services.WeatherServiceUnavailableException
import seg3102.carhms.application.usecases.SendHikeReminder
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.notification.facade.NotificationFacade
import seg3102.carhms.domain.notification.valueobjects.ReminderDetails
import seg3102.carhms.domain.notification.valueobjects.WeatherForecast
import seg3102.carhms.domain.trail.facade.TrailFacade

/** UC09 Envoyer un rappel de randonnée (J-1) avec avertissement météo non bloquant. */
class SendHikeReminderImpl(
    private val hikeFacade: HikeFacade,
    private val trailFacade: TrailFacade,
    private val memberFacade: MemberFacade,
    private val notificationFacade: NotificationFacade,
    private val weatherService: WeatherService,
    private val emailService: EmailService
) : SendHikeReminder {
    override fun sendHikeReminder(command: SendHikeReminderDto): ReminderResultDto {
        val hike = hikeFacade.recordReminderSent(command.hikeId)
        val trail = trailFacade.getTrail(hike.trailId)
        val forecast: WeatherForecast? = try {
            weatherService.forecast(trail.startLocation, hike.schedule.startDateTime.toLocalDate())
        } catch (e: WeatherServiceUnavailableException) {
            null
        }
        val message = notificationFacade.composeReminder(
            ReminderDetails(hike.title, hike.schedule.startDateTime, trail.name, trail.startLocation.toString()),
            forecast
        )
        val confirmed = hike.confirmedRegistrations()
        confirmed.forEach { registration ->
            val hiker = memberFacade.getHiker(registration.hikerId)
            emailService.send(hiker.email, message.subject, message.body)
        }
        return ReminderResultDto(
            hikeId = hike.id,
            emailsSentCount = confirmed.size,
            weatherWarningIncluded = message.includesWeatherWarning,
            weatherForecastSummary = forecast?.summary
        )
    }
}
