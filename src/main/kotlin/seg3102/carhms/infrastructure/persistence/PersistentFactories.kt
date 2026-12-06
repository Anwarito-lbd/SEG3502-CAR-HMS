package seg3102.carhms.infrastructure.persistence

import org.springframework.stereotype.Component
import seg3102.carhms.domain.hike.entities.Hike
import seg3102.carhms.domain.hike.entities.Registration
import seg3102.carhms.domain.hike.factories.HikeFactory
import seg3102.carhms.domain.hike.valueobjects.HikeSchedule
import seg3102.carhms.domain.hike.valueobjects.MeetingPoint
import seg3102.carhms.domain.identity.entities.UserAccount
import seg3102.carhms.domain.identity.factories.UserAccountFactory
import seg3102.carhms.domain.identity.valueobjects.PasswordHash
import seg3102.carhms.domain.identity.valueobjects.Role
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.entities.LeaderCertification
import seg3102.carhms.domain.member.factories.HikerFactory
import seg3102.carhms.domain.member.valueobjects.EmergencyContact
import seg3102.carhms.domain.member.valueobjects.PersonalInfo
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.factories.TrailFactory
import seg3102.carhms.domain.trail.valueobjects.GeoPoint
import seg3102.carhms.domain.trail.valueobjects.TrailSeason
import seg3102.carhms.domain.trail.valueobjects.TrailSector
import seg3102.carhms.domain.trail.valueobjects.TrailSurface
import seg3102.carhms.domain.trail.valueobjects.TrailType
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Component
class PersistentHikeFactory : HikeFactory {
    override fun createHike(
        organizerId: UUID,
        trailId: String,
        difficulty: SkillLevel,
        title: String,
        description: String,
        schedule: HikeSchedule,
        capacity: Int,
        createdAt: LocalDateTime,
        meetingPoint: MeetingPoint?
    ): Hike = Hike(
        UUID.randomUUID(), organizerId, trailId, difficulty, title, description,
        schedule, capacity, createdAt, meetingPoint
    )

    override fun createRegistration(hikerId: UUID, registeredAt: LocalDateTime): Registration =
        Registration(UUID.randomUUID(), hikerId, registeredAt)
}

@Component
class PersistentHikerFactory : HikerFactory {
    override fun createHiker(
        email: String,
        personalInfo: PersonalInfo,
        dateOfBirth: LocalDate,
        emergencyContact: EmergencyContact,
        skillLevel: SkillLevel,
        liabilityWaiverAccepted: Boolean,
        legalGuardianName: String?
    ): Hiker = Hiker(
        UUID.randomUUID(), email, personalInfo, dateOfBirth, emergencyContact,
        skillLevel, liabilityWaiverAccepted, legalGuardianName
    )

    override fun createLeaderCertification(
        certificateNumber: String,
        issueDate: LocalDate,
        expirationDate: LocalDate,
        maxOrganizerLevel: SkillLevel,
        approvedBy: UUID
    ): LeaderCertification = LeaderCertification(
        certificateNumber, issueDate, expirationDate, maxOrganizerLevel, approvedBy
    )
}

@Component
class PersistentTrailFactory : TrailFactory {
    override fun createTrail(
        nccId: String,
        name: String,
        type: TrailType,
        surface: TrailSurface,
        difficulty: SkillLevel,
        season: TrailSeason,
        sector: TrailSector,
        hasParking: Boolean,
        startLocation: GeoPoint,
        isHikingPermitted: Boolean
    ): Trail = Trail(
        nccId, name, type, surface, difficulty, season, sector, hasParking, startLocation, isHikingPermitted
    )
}

@Component
class PersistentUserAccountFactory : UserAccountFactory {
    override fun createUserAccount(id: UUID, email: String, passwordHash: PasswordHash, roles: Set<Role>): UserAccount =
        UserAccount(id, email, passwordHash, roles)
}
