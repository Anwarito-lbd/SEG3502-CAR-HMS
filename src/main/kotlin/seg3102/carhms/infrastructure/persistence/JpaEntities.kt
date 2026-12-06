package seg3102.carhms.infrastructure.persistence

import jakarta.persistence.CascadeType
import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import seg3102.carhms.domain.hike.entities.Hike
import seg3102.carhms.domain.hike.entities.Registration
import seg3102.carhms.domain.hike.valueobjects.CancellationInfo
import seg3102.carhms.domain.hike.valueobjects.HikeSchedule
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.hike.valueobjects.MeetingPoint
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.identity.entities.UserAccount
import seg3102.carhms.domain.identity.valueobjects.PasswordHash
import seg3102.carhms.domain.identity.valueobjects.Role
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.entities.InvitationCode
import seg3102.carhms.domain.member.entities.LeaderCertification
import seg3102.carhms.domain.member.valueobjects.EmergencyContact
import seg3102.carhms.domain.member.valueobjects.MembershipStatus
import seg3102.carhms.domain.member.valueobjects.PersonalInfo
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.valueobjects.GeoPoint
import seg3102.carhms.domain.trail.valueobjects.TrailSeason
import seg3102.carhms.domain.trail.valueobjects.TrailSector
import seg3102.carhms.domain.trail.valueobjects.TrailSurface
import seg3102.carhms.domain.trail.valueobjects.TrailType
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "hikes")
class HikeEntity {
    @Id
    var id: UUID = UUID.randomUUID()
    var organizerId: UUID = UUID.randomUUID()
    var trailId: String = ""

    @Enumerated(EnumType.STRING)
    var difficulty: SkillLevel = SkillLevel.BEGINNER
    var title: String = ""

    @Column(length = 4000)
    var description: String = ""
    var startDateTime: LocalDateTime = LocalDateTime.now()
    var plannedDurationMinutes: Int = 60
    var registrationDeadline: LocalDateTime = LocalDateTime.now()
    var capacity: Int = 1
    var createdAt: LocalDateTime = LocalDateTime.now()

    @Enumerated(EnumType.STRING)
    var status: HikeStatus = HikeStatus.OPEN
    var cancelReason: String? = null
    var cancelledBy: UUID? = null
    var cancelledAt: LocalDateTime? = null
    var closedBy: UUID? = null
    var closedAt: LocalDateTime? = null
    var reminderSentAt: LocalDateTime? = null
    var meetingLatitude: Double? = null
    var meetingLongitude: Double? = null

    @OneToMany(cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "hike_id")
    var registrations: MutableList<RegistrationEntity> = mutableListOf()

    fun syncFrom(hike: Hike) {
        organizerId = hike.organizerId
        trailId = hike.trailId
        difficulty = hike.difficulty
        title = hike.title
        description = hike.description
        startDateTime = hike.schedule.startDateTime
        plannedDurationMinutes = hike.schedule.plannedDurationMinutes
        registrationDeadline = hike.schedule.registrationDeadline
        capacity = hike.capacity
        createdAt = hike.createdAt
        status = hike.status
        cancelReason = hike.cancellation?.reason
        cancelledBy = hike.cancellation?.cancelledBy
        cancelledAt = hike.cancellation?.cancelledAt
        closedBy = hike.closedBy
        closedAt = hike.closedAt
        reminderSentAt = hike.reminderSentAt
        meetingLatitude = hike.meetingPoint?.latitude
        meetingLongitude = hike.meetingPoint?.longitude
        val incoming = hike.registrations.associateBy { it.id }
        registrations.removeIf { it.id !in incoming }
        val existing = registrations.associateBy { it.id }
        hike.registrations.forEach { registration ->
            val row = existing[registration.id]
            if (row == null) {
                registrations.add(
                    RegistrationEntity().apply {
                        id = registration.id
                        hikerId = registration.hikerId
                        registeredAt = registration.registeredAt
                        status = registration.status
                    }
                )
            } else {
                row.hikerId = registration.hikerId
                row.registeredAt = registration.registeredAt
                row.status = registration.status
            }
        }
    }

    fun toDomain(): Hike {
        val meeting = if (meetingLatitude != null && meetingLongitude != null) {
            MeetingPoint(meetingLatitude!!, meetingLongitude!!)
        } else {
            null
        }
        val hike = Hike(
            id = id,
            organizerId = organizerId,
            trailId = trailId,
            difficulty = difficulty,
            title = title,
            description = description,
            schedule = HikeSchedule(startDateTime, plannedDurationMinutes, registrationDeadline),
            capacity = capacity,
            createdAt = createdAt,
            meetingPoint = meeting
        )
        val cancellation = if (cancelReason != null && cancelledBy != null && cancelledAt != null) {
            CancellationInfo(cancelReason!!, cancelledBy!!, cancelledAt!!)
        } else {
            null
        }
        hike.restore(
            status = status,
            registrations = registrations.map { Registration(it.id, it.hikerId, it.registeredAt, it.status) },
            cancellation = cancellation,
            closedBy = closedBy,
            closedAt = closedAt,
            reminderSentAt = reminderSentAt
        )
        return hike
    }
}

@Entity
@Table(name = "registrations")
class RegistrationEntity {
    @Id
    var id: UUID = UUID.randomUUID()
    var hikerId: UUID = UUID.randomUUID()
    var registeredAt: LocalDateTime = LocalDateTime.now()

    @Enumerated(EnumType.STRING)
    var status: RegistrationStatus = RegistrationStatus.CONFIRMED
}

@Entity
@Table(name = "hikers")
class HikerEntity {
    @Id
    var id: UUID = UUID.randomUUID()

    @Column(nullable = false, unique = true)
    var email: String = ""
    var firstName: String = ""
    var lastName: String = ""
    var phone: String = ""
    var homeAddress: String = ""
    var dateOfBirth: LocalDate = LocalDate.now()
    var emergencyName: String = ""
    var emergencyPhone: String = ""

    @Enumerated(EnumType.STRING)
    var skillLevel: SkillLevel = SkillLevel.BEGINNER
    var liabilityWaiverAccepted: Boolean = false
    var legalGuardianName: String? = null

    @Enumerated(EnumType.STRING)
    var membershipStatus: MembershipStatus = MembershipStatus.ACTIVE
    var certificateNumber: String? = null
    var certificationIssueDate: LocalDate? = null
    var certificationExpirationDate: LocalDate? = null

    @Enumerated(EnumType.STRING)
    var maxOrganizerLevel: SkillLevel? = null
    var certificationApprovedBy: UUID? = null

    fun syncFrom(hiker: Hiker) {
        email = hiker.email
        firstName = hiker.personalInfo.firstName
        lastName = hiker.personalInfo.lastName
        phone = hiker.personalInfo.phone
        homeAddress = hiker.personalInfo.homeAddress
        dateOfBirth = hiker.dateOfBirth
        emergencyName = hiker.emergencyContact.name
        emergencyPhone = hiker.emergencyContact.phone
        skillLevel = hiker.skillLevel
        liabilityWaiverAccepted = hiker.liabilityWaiverAccepted
        legalGuardianName = hiker.legalGuardianName
        membershipStatus = hiker.membershipStatus
        val certification = hiker.certification
        certificateNumber = certification?.certificateNumber
        certificationIssueDate = certification?.issueDate
        certificationExpirationDate = certification?.expirationDate
        maxOrganizerLevel = certification?.maxOrganizerLevel
        certificationApprovedBy = certification?.approvedBy
    }

    fun toDomain(): Hiker {
        val hiker = Hiker(
            id = id,
            email = email,
            personalInfo = PersonalInfo(firstName, lastName, phone, homeAddress),
            dateOfBirth = dateOfBirth,
            emergencyContact = EmergencyContact(emergencyName, emergencyPhone),
            skillLevel = skillLevel,
            liabilityWaiverAccepted = liabilityWaiverAccepted,
            legalGuardianName = legalGuardianName,
            membershipStatus = membershipStatus
        )
        val number = certificateNumber
        val issued = certificationIssueDate
        val expires = certificationExpirationDate
        val level = maxOrganizerLevel
        val approver = certificationApprovedBy
        if (number != null && issued != null && expires != null && level != null && approver != null) {
            hiker.assignCertification(LeaderCertification(number, issued, expires, level, approver))
        }
        return hiker
    }
}

@Entity
@Table(name = "invitation_codes")
class InvitationEntity {
    @Id
    var code: String = ""
    var email: String = ""
    var issuedAt: LocalDateTime = LocalDateTime.now()
    var usedAt: LocalDateTime? = null
    var usedBy: UUID? = null

    fun syncFrom(invitation: InvitationCode) {
        email = invitation.email
        issuedAt = invitation.issuedAt
        usedAt = invitation.usedAt
        usedBy = invitation.usedBy
    }

    fun toDomain(): InvitationCode {
        val invitation = InvitationCode(code, email, issuedAt)
        val at = usedAt
        val by = usedBy
        if (at != null && by != null) invitation.markUsed(by, at)
        return invitation
    }
}

@Entity
@Table(name = "trails")
class TrailEntity {
    @Id
    var id: String = ""
    var name: String = ""

    @Enumerated(EnumType.STRING)
    var type: TrailType = TrailType.TRAIL

    @Enumerated(EnumType.STRING)
    var surface: TrailSurface = TrailSurface.DIRT

    @Enumerated(EnumType.STRING)
    var difficulty: SkillLevel = SkillLevel.BEGINNER

    @Enumerated(EnumType.STRING)
    var season: TrailSeason = TrailSeason.ALL_YEAR

    @Enumerated(EnumType.STRING)
    var sector: TrailSector = TrailSector.GATINEAU_PARK
    var hasParking: Boolean = false
    var startLatitude: Double = 0.0
    var startLongitude: Double = 0.0
    var hikingPermitted: Boolean = true

    fun syncFrom(trail: Trail) {
        name = trail.name
        type = trail.type
        surface = trail.surface
        difficulty = trail.difficulty
        season = trail.season
        sector = trail.sector
        hasParking = trail.hasParking
        startLatitude = trail.startLocation.latitude
        startLongitude = trail.startLocation.longitude
        hikingPermitted = trail.isHikingPermitted
    }

    fun toDomain(): Trail = Trail(
        id = id,
        name = name,
        type = type,
        surface = surface,
        difficulty = difficulty,
        season = season,
        sector = sector,
        hasParking = hasParking,
        startLocation = GeoPoint(startLatitude, startLongitude),
        isHikingPermitted = hikingPermitted
    )
}

@Entity
@Table(name = "user_accounts")
class UserAccountEntity {
    @Id
    var id: UUID = UUID.randomUUID()

    @Column(nullable = false, unique = true)
    var email: String = ""

    @Column(nullable = false, length = 120)
    var passwordHash: String = ""

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = [JoinColumn(name = "account_id")])
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    var roles: MutableSet<Role> = mutableSetOf()

    fun syncFrom(account: UserAccount) {
        email = account.email.lowercase()
        passwordHash = account.passwordHash.value
        roles.clear()
        roles.addAll(account.roles)
    }

    fun toDomain(): UserAccount = UserAccount(id, email, PasswordHash(passwordHash), roles.toSet())
}
