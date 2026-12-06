package seg3102.carhms.domain.hike.entities

import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.hike.valueobjects.CancellationInfo
import seg3102.carhms.domain.hike.valueobjects.HikeSchedule
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.hike.valueobjects.MeetingPoint
import seg3102.carhms.domain.hike.valueobjects.RegistrationOutcome
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.hike.valueobjects.SignUpCancellationOutcome
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

/**
 * Randonnée : racine de l'agrégat Hike (domaine cœur).
 * L'agrégat contient ses inscriptions (0..*) ; la liste d'attente est la sous-liste
 * des inscriptions WAITLISTED en ordre FIFO. Le sentier et l'organisateur sont
 * référencés par identifiant.
 */
class Hike(
    val id: UUID,
    val organizerId: UUID,
    val trailId: String,
    val difficulty: SkillLevel,
    val title: String,
    val description: String,
    val schedule: HikeSchedule,
    val capacity: Int,
    val createdAt: LocalDateTime,
    val meetingPoint: MeetingPoint? = null
) {
    init {
        if (title.isBlank()) throw DomainException("Le titre de la randonnée est obligatoire")
        if (capacity <= 0) throw DomainException("La capacité doit être positive")
    }

    var status: HikeStatus = HikeStatus.OPEN
        private set
    private val _registrations: MutableList<Registration> = mutableListOf()
    val registrations: List<Registration> get() = _registrations.toList()
    var cancellation: CancellationInfo? = null
        private set
    var closedBy: UUID? = null
        private set
    var closedAt: LocalDateTime? = null
        private set
    var reminderSentAt: LocalDateTime? = null
        private set

    /**
     * Reconstitue l'état persisté. Réservé à l'adaptateur de persistance du même module :
     * les transitions métier passent par [register], [close], [cancel] et [markReminderSent].
     */
    internal fun restore(
        status: HikeStatus,
        registrations: List<Registration>,
        cancellation: CancellationInfo?,
        closedBy: UUID?,
        closedAt: LocalDateTime?,
        reminderSentAt: LocalDateTime?
    ) {
        this.status = status
        _registrations.clear()
        _registrations.addAll(registrations)
        this.cancellation = cancellation
        this.closedBy = closedBy
        this.closedAt = closedAt
        this.reminderSentAt = reminderSentAt
    }

    fun confirmedRegistrations(): List<Registration> =
        _registrations.filter { it.status == RegistrationStatus.CONFIRMED }

    /** Liste d'attente FIFO (ordre chronologique d'inscription). */
    fun waitlist(): List<Registration> =
        _registrations.filter { it.status == RegistrationStatus.WAITLISTED }.sortedBy { it.registeredAt }

    fun remainingSeats(): Int = capacity - confirmedRegistrations().size

    fun activeRegistrationOf(hikerId: UUID): Registration? =
        _registrations.firstOrNull { it.hikerId == hikerId && it.isActive }

    fun waitlistPositionOf(hikerId: UUID): Int? =
        waitlist().indexOfFirst { it.hikerId == hikerId }.takeIf { it >= 0 }?.plus(1)

    fun isScheduledOn(date: LocalDate): Boolean = schedule.startDateTime.toLocalDate() == date

    /** Inscriptions et annulations individuelles acceptées : OPEN/FULL et date limite non échue. */
    fun acceptsRegistrationChanges(now: LocalDateTime): Boolean =
        (status == HikeStatus.OPEN || status == HikeStatus.FULL) && !schedule.isDeadlinePassed(now)

    fun register(registration: Registration, now: LocalDateTime): RegistrationOutcome {
        if (!acceptsRegistrationChanges(now)) {
            throw DomainException("La randonnée « $title » est fermée aux inscriptions")
        }
        if (activeRegistrationOf(registration.hikerId) != null) {
            throw DomainException("Le randonneur est déjà inscrit à « $title »")
        }
        var becameFull = false
        if (status == HikeStatus.OPEN && remainingSeats() > 0) {
            registration.confirm()
            _registrations.add(registration)
            if (remainingSeats() == 0) {
                status = HikeStatus.FULL
                becameFull = true
            }
        } else {
            registration.placeOnWaitlist()
            _registrations.add(registration)
        }
        return RegistrationOutcome(registration, waitlistPositionOf(registration.hikerId), becameFull)
    }

    fun cancelRegistration(hikerId: UUID, now: LocalDateTime): SignUpCancellationOutcome {
        if (!acceptsRegistrationChanges(now)) {
            throw DomainException("La randonnée « $title » est fermée : l'annulation n'est plus acceptée")
        }
        val registration = activeRegistrationOf(hikerId)
            ?: throw DomainException("Aucune inscription active pour ce randonneur")
        val wasConfirmed = registration.status == RegistrationStatus.CONFIRMED
        registration.cancel()
        var promoted: Registration? = null
        var reopened = false
        if (wasConfirmed) {
            promoted = waitlist().firstOrNull()
            if (promoted != null) {
                promoted.confirm()
            } else if (status == HikeStatus.FULL) {
                status = HikeStatus.OPEN
                reopened = true
            }
        }
        return SignUpCancellationOutcome(registration, promoted, reopened)
    }

    /** Fermeture à l'échéance : fige les confirmés et expire la liste d'attente. */
    fun close(closedBy: UUID?, now: LocalDateTime): List<Registration> {
        if (status != HikeStatus.OPEN && status != HikeStatus.FULL) {
            throw DomainException("Seule une randonnée OPEN ou FULL peut être fermée (statut : $status)")
        }
        if (!schedule.isDeadlinePassed(now)) {
            throw DomainException("La date limite d'inscription n'est pas encore échue")
        }
        val expired = waitlist()
        expired.forEach { it.expire() }
        status = HikeStatus.CLOSED
        this.closedBy = closedBy
        closedAt = now
        return expired
    }

    /** Annulation par l'organisateur assigné ou un administrateur, avant le début. */
    fun cancel(reason: String, cancelledBy: UUID, byAdministrator: Boolean, now: LocalDateTime): List<Registration> {
        if (cancelledBy != organizerId && !byAdministrator) {
            throw DomainException("Seul l'organisateur assigné ou un administrateur peut annuler la randonnée")
        }
        if (reason.isBlank()) throw DomainException("Le motif d'annulation est obligatoire")
        if (status == HikeStatus.CANCELLED || status == HikeStatus.COMPLETED) {
            throw DomainException("La randonnée ne peut plus être annulée (statut : $status)")
        }
        if (!now.isBefore(schedule.startDateTime)) {
            throw DomainException("La randonnée a déjà débuté")
        }
        val affected = _registrations.filter { it.isActive }
        affected.forEach { it.cancel() }
        status = HikeStatus.CANCELLED
        cancellation = CancellationInfo(reason, cancelledBy, now)
        return affected
    }

    /** Consigne l'envoi du rappel J-1 (une seule fois, randonnée non annulée, départ le lendemain). */
    fun markReminderSent(now: LocalDateTime) {
        if (status == HikeStatus.CANCELLED) throw DomainException("Aucun rappel pour une randonnée annulée")
        if (!isScheduledOn(now.toLocalDate().plusDays(1))) {
            throw DomainException("Le rappel n'est envoyé que la veille (J-1) de la randonnée")
        }
        if (reminderSentAt != null) throw DomainException("Le rappel a déjà été envoyé")
        reminderSentAt = now
    }
}
