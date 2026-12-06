package seg3102.carhms.domain.member.facade

import seg3102.carhms.application.dtos.queries.RegisterCertificationDto
import seg3102.carhms.application.dtos.queries.RegisterHikerDto
import seg3102.carhms.application.dtos.queries.UpdateHikerProfileDto
import seg3102.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.common.EntityNotFoundException
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.events.HikerProfileUpdated
import seg3102.carhms.domain.member.events.HikerRegistered
import seg3102.carhms.domain.member.events.InvitationCodeUsed
import seg3102.carhms.domain.member.events.LeaderCertificationRegistered
import seg3102.carhms.domain.member.events.MembershipStatusChanged
import seg3102.carhms.domain.member.factories.HikerFactory
import seg3102.carhms.domain.member.repositories.HikerRepository
import seg3102.carhms.domain.member.repositories.InvitationCodeRepository
import seg3102.carhms.domain.member.services.LiabilityWaiverPolicy
import seg3102.carhms.domain.member.valueobjects.EmergencyContact
import seg3102.carhms.domain.member.valueobjects.PersonalInfo
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class MemberFacadeImpl(
    private val hikerRepository: HikerRepository,
    private val invitationCodeRepository: InvitationCodeRepository,
    private val hikerFactory: HikerFactory,
    private val eventEmitter: DomainEventEmitter,
    private val clock: Clock,
    private val waiverPolicy: LiabilityWaiverPolicy = LiabilityWaiverPolicy()
) : MemberFacade {

    override fun registerHiker(hikerInfo: RegisterHikerDto): UUID {
        val now = LocalDateTime.now(clock)
        val invitation = invitationCodeRepository.findByCode(hikerInfo.invitationCode)
            ?: throw DomainException("Code d'invitation invalide : ${hikerInfo.invitationCode}")
        invitation.checkUsableBy(hikerInfo.email)
        if (hikerRepository.findByEmail(hikerInfo.email) != null) {
            throw DomainException("Un randonneur existe déjà pour le courriel ${hikerInfo.email}")
        }
        waiverPolicy.check(
            hikerInfo.dateOfBirth, hikerInfo.liabilityWaiverAccepted,
            hikerInfo.legalGuardianName, now.toLocalDate()
        )
        val hiker = hikerFactory.createHiker(
            email = hikerInfo.email,
            personalInfo = PersonalInfo(hikerInfo.firstName, hikerInfo.lastName, hikerInfo.phone, hikerInfo.homeAddress),
            dateOfBirth = hikerInfo.dateOfBirth,
            emergencyContact = EmergencyContact(hikerInfo.emergencyContactName, hikerInfo.emergencyContactPhone),
            skillLevel = hikerInfo.skillLevel,
            liabilityWaiverAccepted = hikerInfo.liabilityWaiverAccepted,
            legalGuardianName = hikerInfo.legalGuardianName
        )
        invitation.markUsed(hiker.id, now)
        hikerRepository.save(hiker)
        invitationCodeRepository.save(invitation)
        eventEmitter.emit(HikerRegistered(hiker.id, hiker.email, now))
        eventEmitter.emit(InvitationCodeUsed(invitation.code, hiker.id, now))
        return hiker.id
    }

    override fun updateHikerProfile(profileInfo: UpdateHikerProfileDto): Boolean {
        val hiker = getHiker(profileInfo.hikerId)
        hiker.updateProfile(
            PersonalInfo(profileInfo.firstName, profileInfo.lastName, profileInfo.phone, profileInfo.homeAddress),
            EmergencyContact(profileInfo.emergencyContactName, profileInfo.emergencyContactPhone),
            profileInfo.skillLevel
        )
        hikerRepository.save(hiker)
        eventEmitter.emit(HikerProfileUpdated(hiker.id, LocalDateTime.now(clock)))
        return true
    }

    override fun updateMembershipStatus(statusInfo: UpdateMembershipStatusDto): Boolean {
        val hiker = getHiker(statusInfo.hikerId)
        val oldStatus = hiker.membershipStatus
        hiker.changeMembershipStatus(statusInfo.status)
        hikerRepository.save(hiker)
        eventEmitter.emit(
            MembershipStatusChanged(hiker.id, oldStatus, statusInfo.status, statusInfo.updatedBy, LocalDateTime.now(clock))
        )
        return true
    }

    override fun registerLeaderCertification(certificationInfo: RegisterCertificationDto): Boolean {
        val hiker = getHiker(certificationInfo.hikerId)
        val certification = hikerFactory.createLeaderCertification(
            certificationInfo.certificateNumber,
            certificationInfo.issueDate,
            certificationInfo.expirationDate,
            certificationInfo.maxOrganizerLevel,
            certificationInfo.approvedBy
        )
        if (certification.expirationDate.isBefore(LocalDate.now(clock))) {
            throw DomainException("Impossible d'enregistrer une certification déjà expirée")
        }
        hiker.assignCertification(certification)
        hikerRepository.save(hiker)
        eventEmitter.emit(
            LeaderCertificationRegistered(
                hiker.id, certification.certificateNumber, certification.maxOrganizerLevel,
                certification.approvedBy, LocalDateTime.now(clock)
            )
        )
        return true
    }

    override fun getHiker(hikerId: UUID): Hiker =
        hikerRepository.find(hikerId) ?: throw EntityNotFoundException("Randonneur introuvable : $hikerId")

    override fun listHikers(): List<Hiker> = hikerRepository.findAll()
}
