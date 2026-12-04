package seg3102.carhms.domain.notification.facade

import seg3102.carhms.domain.notification.services.MessageComposer
import seg3102.carhms.domain.notification.valueobjects.EmailMessage
import seg3102.carhms.domain.notification.valueobjects.ReminderDetails
import seg3102.carhms.domain.notification.valueobjects.WeatherForecast

class NotificationFacadeImpl(
    private val composer: MessageComposer = MessageComposer()
) : NotificationFacade {
    override fun composeSignUpConfirmation(hikeTitle: String) = composer.signUpConfirmation(hikeTitle)
    override fun composeWaitlistNotice(hikeTitle: String, position: Int) = composer.waitlistNotice(hikeTitle, position)
    override fun composePromotionNotice(hikeTitle: String) = composer.promotionNotice(hikeTitle)
    override fun composeWaitlistExpiredNotice(hikeTitle: String) = composer.waitlistExpiredNotice(hikeTitle)
    override fun composeCancellationNotice(hikeTitle: String, reason: String) =
        composer.cancellationNotice(hikeTitle, reason)
    override fun composeReminder(details: ReminderDetails, forecast: WeatherForecast?): EmailMessage =
        composer.reminder(details, forecast)
}
