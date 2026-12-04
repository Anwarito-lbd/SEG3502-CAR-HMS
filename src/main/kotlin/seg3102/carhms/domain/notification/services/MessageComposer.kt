package seg3102.carhms.domain.notification.services

import seg3102.carhms.domain.notification.valueobjects.EmailMessage
import seg3102.carhms.domain.notification.valueobjects.ReminderDetails
import seg3102.carhms.domain.notification.valueobjects.WeatherForecast
import java.time.format.DateTimeFormatter

/** Service de domaine : composition du contenu des courriels transactionnels. */
class MessageComposer {
    private val dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

    fun signUpConfirmation(hikeTitle: String) = EmailMessage(
        "Inscription confirmée : $hikeTitle",
        "Votre inscription à la randonnée « $hikeTitle » est confirmée."
    )

    fun waitlistNotice(hikeTitle: String, position: Int) = EmailMessage(
        "Liste d'attente : $hikeTitle",
        "La randonnée « $hikeTitle » est complète. Vous êtes en position $position sur la liste d'attente."
    )

    fun promotionNotice(hikeTitle: String) = EmailMessage(
        "Place confirmée : $hikeTitle",
        "Une place s'est libérée : votre inscription à « $hikeTitle » est maintenant confirmée automatiquement."
    )

    fun waitlistExpiredNotice(hikeTitle: String) = EmailMessage(
        "Inscriptions closes : $hikeTitle",
        "Les inscriptions à « $hikeTitle » sont closes ; votre demande en liste d'attente a expiré."
    )

    fun cancellationNotice(hikeTitle: String, reason: String) = EmailMessage(
        "Randonnée annulée : $hikeTitle",
        "La randonnée « $hikeTitle » est annulée. Motif : $reason"
    )

    fun reminder(details: ReminderDetails, forecast: WeatherForecast?): EmailMessage {
        val warning = forecast?.takeIf { it.requiresWarning }
        val body = buildString {
            appendLine("Rappel : la randonnée « ${details.hikeTitle} » a lieu demain.")
            appendLine("Date : ${details.startDateTime.format(dateFormat)}")
            appendLine("Heure : ${details.startDateTime.format(timeFormat)}")
            appendLine("Sentier : ${details.trailName}")
            appendLine("Point de rassemblement : ${details.meetingPoint}")
            if (warning != null) {
                appendLine("[AVERTISSEMENT MÉTÉO] ${warning.condition} prévue : ${warning.summary}")
            }
        }
        return EmailMessage("Rappel J-1 : ${details.hikeTitle}", body, warning != null)
    }
}
