package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.AccountViewDto
import seg3102.carhms.application.dtos.queries.HikerAdminDto
import seg3102.carhms.application.dtos.queries.HikerProfileDto
import seg3102.carhms.application.usecases.AccountView
import seg3102.carhms.application.usecases.ListHikers
import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.common.EntityNotFoundException
import seg3102.carhms.domain.identity.facade.IdentityFacade
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.facade.MemberFacade
import java.util.UUID

class AccountViewImpl(
    private val identityFacade: IdentityFacade,
    private val memberFacade: MemberFacade
) : AccountView {
    override fun me(userId: UUID): AccountViewDto {
        val account = identityFacade.findAccount(userId)
            ?: throw EntityNotFoundException("Compte introuvable : $userId")
        val hiker = findHiker(userId)
        return AccountViewDto(
            id = account.id,
            email = account.email,
            roles = account.roles.sortedBy { it.name },
            displayName = hiker?.fullName ?: "Administrateur",
            hiker = hiker?.toProfile()
        )
    }

    private fun findHiker(userId: UUID): Hiker? =
        try {
            memberFacade.getHiker(userId)
        } catch (ex: EntityNotFoundException) {
            null
        }
}

class ListHikersImpl(
    private val identityFacade: IdentityFacade,
    private val memberFacade: MemberFacade
) : ListHikers {
    override fun listHikers(requestedBy: UUID): List<HikerAdminDto> {
        if (!identityFacade.isAdministrator(requestedBy)) {
            throw DomainException("Opération réservée aux administrateurs du club")
        }
        return memberFacade.listHikers()
            .sortedBy { it.personalInfo.lastName }
            .map { hiker ->
                HikerAdminDto(
                    id = hiker.id,
                    email = hiker.email,
                    firstName = hiker.personalInfo.firstName,
                    lastName = hiker.personalInfo.lastName,
                    phone = hiker.personalInfo.phone,
                    homeAddress = hiker.personalInfo.homeAddress,
                    skillLevel = hiker.skillLevel,
                    membershipStatus = hiker.membershipStatus,
                    emergencyContactName = hiker.emergencyContact.name,
                    emergencyContactPhone = hiker.emergencyContact.phone,
                    certificateNumber = hiker.certification?.certificateNumber,
                    certificationExpiresOn = hiker.certification?.expirationDate,
                    maxOrganizerLevel = hiker.certification?.maxOrganizerLevel
                )
            }
    }
}

private fun Hiker.toProfile(): HikerProfileDto = HikerProfileDto(
    id = id,
    firstName = personalInfo.firstName,
    lastName = personalInfo.lastName,
    phone = personalInfo.phone,
    homeAddress = personalInfo.homeAddress,
    dateOfBirth = dateOfBirth,
    emergencyContactName = emergencyContact.name,
    emergencyContactPhone = emergencyContact.phone,
    skillLevel = skillLevel,
    membershipStatus = membershipStatus,
    certificateNumber = certification?.certificateNumber,
    certificationExpiresOn = certification?.expirationDate,
    maxOrganizerLevel = certification?.maxOrganizerLevel
)
