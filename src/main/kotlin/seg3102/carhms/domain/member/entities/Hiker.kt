package seg3102.carhms.domain.member.entities

import seg3102.carhms.domain.member.valueobjects.EmergencyContact
import seg3102.carhms.domain.member.valueobjects.MembershipStatus
import seg3102.carhms.domain.member.valueobjects.PersonalInfo
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.util.UUID

/**
 * Randonneur : racine de l'agrégat Hiker.
 * L'agrégat contient le contact d'urgence (1) et la certification de chef de randonnée (0..1).
 */
class Hiker(
    val id: UUID,
    val email: String,
    personalInfo: PersonalInfo,
    val dateOfBirth: LocalDate,
    emergencyContact: EmergencyContact,
    skillLevel: SkillLevel,
    val liabilityWaiverAccepted: Boolean,
    val legalGuardianName: String?,
    membershipStatus: MembershipStatus = MembershipStatus.ACTIVE
) {
    var personalInfo: PersonalInfo = personalInfo
        private set
    var emergencyContact: EmergencyContact = emergencyContact
        private set
    var skillLevel: SkillLevel = skillLevel
        private set
    var membershipStatus: MembershipStatus = membershipStatus
        private set
    var certification: LeaderCertification? = null
        private set

    val fullName: String get() = personalInfo.fullName

    fun hasActiveMembership(): Boolean = membershipStatus == MembershipStatus.ACTIVE

    fun updateProfile(info: PersonalInfo, contact: EmergencyContact, level: SkillLevel) {
        personalInfo = info
        emergencyContact = contact
        skillLevel = level
    }

    fun changeMembershipStatus(status: MembershipStatus) {
        membershipStatus = status
    }

    fun assignCertification(newCertification: LeaderCertification) {
        certification = newCertification
    }

    /** Vrai si le randonneur détient une certification valide à la date donnée. */
    fun isLeaderOn(date: LocalDate): Boolean = certification?.isValidOn(date) == true
}
