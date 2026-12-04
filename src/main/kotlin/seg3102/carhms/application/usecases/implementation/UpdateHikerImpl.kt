package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.RegisterCertificationDto
import seg3102.carhms.application.dtos.queries.UpdateHikerProfileDto
import seg3102.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3102.carhms.application.usecases.UpdateHiker
import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.identity.facade.IdentityFacade
import seg3102.carhms.domain.member.facade.MemberFacade

/** UC07 Mettre à jour un randonneur (profil, statut d'adhésion, certification). */
class UpdateHikerImpl(
    private val memberFacade: MemberFacade,
    private val identityFacade: IdentityFacade
) : UpdateHiker {
    override fun updateHikerProfile(command: UpdateHikerProfileDto): Boolean =
        memberFacade.updateHikerProfile(command)

    override fun updateMembershipStatus(command: UpdateMembershipStatusDto): Boolean {
        requireAdministrator(identityFacade.isAdministrator(command.updatedBy))
        return memberFacade.updateMembershipStatus(command)
    }

    override fun registerLeaderCertification(command: RegisterCertificationDto): Boolean {
        requireAdministrator(identityFacade.isAdministrator(command.approvedBy))
        return memberFacade.registerLeaderCertification(command)
    }

    private fun requireAdministrator(isAdministrator: Boolean) {
        if (!isAdministrator) throw DomainException("Opération réservée aux administrateurs du club")
    }
}
