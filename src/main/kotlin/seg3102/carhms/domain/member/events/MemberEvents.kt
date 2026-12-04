package seg3102.carhms.domain.member.events

import seg3102.carhms.domain.common.DomainEvent
import seg3102.carhms.domain.member.valueobjects.MembershipStatus
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDateTime
import java.util.UUID

data class HikerRegistered(
    val hikerId: UUID,
    val email: String,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class InvitationCodeUsed(
    val code: String,
    val hikerId: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class HikerProfileUpdated(
    val hikerId: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class MembershipStatusChanged(
    val hikerId: UUID,
    val oldStatus: MembershipStatus,
    val newStatus: MembershipStatus,
    val changedBy: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent

data class LeaderCertificationRegistered(
    val hikerId: UUID,
    val certificateNumber: String,
    val maxOrganizerLevel: SkillLevel,
    val approvedBy: UUID,
    override val occurredOn: LocalDateTime,
    override val eventId: UUID = UUID.randomUUID()
) : DomainEvent
