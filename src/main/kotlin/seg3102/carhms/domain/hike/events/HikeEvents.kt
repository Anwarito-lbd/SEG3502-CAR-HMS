package seg3102.carhms.domain.hike.events

import seg3102.carhms.domain.common.DomainEvent
import java.time.LocalDateTime
import java.util.UUID

data class HikeCreated(
    val hikeId: UUID,
    val organizerId: UUID,
    val trailId: String,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class RegistrationConfirmed(
    val hikeId: UUID,
    val registrationId: UUID,
    val hikerId: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class HikerWaitlisted(
    val hikeId: UUID,
    val registrationId: UUID,
    val hikerId: UUID,
    val position: Int,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class HikeBecameFull(
    val hikeId: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class RegistrationCancelled(
    val hikeId: UUID,
    val registrationId: UUID,
    val hikerId: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class HikerPromotedFromWaitlist(
    val hikeId: UUID,
    val registrationId: UUID,
    val hikerId: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class HikeReopened(
    val hikeId: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class HikeClosed(
    val hikeId: UUID,
    val closedBy: UUID?,
    val expiredRegistrationIds: List<UUID>,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class HikeCancelled(
    val hikeId: UUID,
    val cancelledBy: UUID,
    val reason: String,
    val cancelledRegistrationIds: List<UUID>,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class HikeReminderSent(
    val hikeId: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent
