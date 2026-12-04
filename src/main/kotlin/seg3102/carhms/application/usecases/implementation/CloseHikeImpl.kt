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
        val expiredHikerIds = hikeFacade.closeHike(command.hikeId, command.closedBy)
        if (expiredHikerIds.isNotEmpty()) {
            val hike = hikeFacade.getHike(command.hikeId)
            val message = notificationFacade.composeWaitlistExpiredNotice(hike.title)
            expiredHikerIds.forEach { hikerId ->
                val hiker = memberFacade.getHiker(hikerId)
                emailService.send(hiker.email, message.subject, message.body)
            }
        }
        return true
    }
}
