package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.CloseHikeDto
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.usecases.CloseHike
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.notification.facade.NotificationFacade

/** UC02 Fermer une randonnée (planificateur ou administrateur). */
class CloseHikeImpl(
    private val hikeFacade: HikeFacade,
    private val memberFacade: MemberFacade,
    private val notificationFacade: NotificationFacade,
    private val emailService: EmailService
) : CloseHike {
    override fun closeHike(command: CloseHikeDto): Boolean {
        TODO("Implémentation du cas d'utilisation à venir")
    }
}
