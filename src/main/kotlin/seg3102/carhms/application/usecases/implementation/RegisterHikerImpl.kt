package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.RegisterHikerDto
import seg3102.carhms.application.usecases.RegisterHiker
import seg3102.carhms.domain.member.facade.MemberFacade
import java.util.UUID

/** UC06 Enregistrer un randonneur à l'aide d'un code d'invitation. */
class RegisterHikerImpl(
    private val memberFacade: MemberFacade
) : RegisterHiker {
    override fun registerHiker(command: RegisterHikerDto): UUID {
        TODO("Implémentation du cas d'utilisation à venir")
    }
}
