package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.CancelSignUpDto
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.usecases.CancelSignUp
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.notification.facade.NotificationFacade

/** UC04 Annuler une inscription (avec repêchage FIFO). */
class CancelSignUpImpl(
    private val hikeFacade: HikeFacade,
    private val memberFacade: MemberFacade,
    private val notificationFacade: NotificationFacade,
    private val emailService: EmailService
) : CancelSignUp {
    override fun cancelSignUp(command: CancelSignUpDto): Boolean {
        TODO("Implémentation du cas d'utilisation à venir")
    }
}
