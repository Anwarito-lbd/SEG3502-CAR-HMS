package seg3102.carhms.domain.notification.facade

import seg3102.carhms.domain.notification.valueobjects.EmailMessage
import seg3102.carhms.domain.notification.valueobjects.ReminderDetails
import seg3102.carhms.domain.notification.valueobjects.WeatherForecast

/** Façade du sous-domaine Notifications & Météo. */
interface NotificationFacade {
    fun composeSignUpConfirmation(hikeTitle: String): EmailMessage
    fun composeWaitlistNotice(hikeTitle: String, position: Int): EmailMessage
    fun composePromotionNotice(hikeTitle: String): EmailMessage
    fun composeWaitlistExpiredNotice(hikeTitle: String): EmailMessage
    fun composeCancellationNotice(hikeTitle: String, reason: String): EmailMessage
    fun composeReminder(details: ReminderDetails, forecast: WeatherForecast?): EmailMessage
}
