package seg3102.carhms.domain.member.factories

import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.entities.LeaderCertification
import seg3102.carhms.domain.member.valueobjects.EmergencyContact
import seg3102.carhms.domain.member.valueobjects.PersonalInfo
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.util.UUID

/** Fabrique des entités du sous-domaine Membres (implémentée par un stub au livrable 2). */
interface HikerFactory {
    fun createHiker(
        email: String,
        personalInfo: PersonalInfo,
        dateOfBirth: LocalDate,
        emergencyContact: EmergencyContact,
        skillLevel: SkillLevel,
        liabilityWaiverAccepted: Boolean,
        legalGuardianName: String?
    ): Hiker

    fun createLeaderCertification(
        certificateNumber: String,
        issueDate: LocalDate,
        expirationDate: LocalDate,
        maxOrganizerLevel: SkillLevel,
        approvedBy: UUID
    ): LeaderCertification
}
