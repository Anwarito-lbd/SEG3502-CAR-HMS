package seg3102.carhms.domain.hike.entities

import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import java.time.LocalDateTime
import java.util.UUID

/**
 * Inscription d'un randonneur à une randonnée (entité interne à l'agrégat Hike).
 * Ses transitions d'état ne sont déclenchées que par la racine Hike.
 */
class Registration(
    val id: UUID,
    val hikerId: UUID,
    val registeredAt: LocalDateTime,
    status: RegistrationStatus = RegistrationStatus.CONFIRMED
) {
    var status: RegistrationStatus = status
        private set

    val isActive: Boolean
        get() = status == RegistrationStatus.CONFIRMED || status == RegistrationStatus.WAITLISTED

    internal fun confirm() { status = RegistrationStatus.CONFIRMED }
    internal fun placeOnWaitlist() { status = RegistrationStatus.WAITLISTED }
    internal fun cancel() { status = RegistrationStatus.CANCELLED }
    internal fun expire() { status = RegistrationStatus.WAITLIST_EXPIRED }
}
