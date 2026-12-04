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
    override fun updateHikerProfile(command: UpdateHikerProfileDto): Boolean {
        TODO("Implémentation du cas d'utilisation à venir")
    }

    override fun updateMembershipStatus(command: UpdateMembershipStatusDto): Boolean {
        TODO("Implémentation du cas d'utilisation à venir")
    }

    override fun registerLeaderCertification(command: RegisterCertificationDto): Boolean {
        TODO("Implémentation du cas d'utilisation à venir")
    }
}
