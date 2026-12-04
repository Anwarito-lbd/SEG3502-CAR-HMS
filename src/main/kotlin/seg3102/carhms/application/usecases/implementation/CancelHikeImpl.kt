package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.CancelHikeDto
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.usecases.CancelHike
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.identity.facade.IdentityFacade
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.notification.facade.NotificationFacade

/** UC08 Annuler une randonnée (organisateur assigné ou administrateur). */
class CancelHikeImpl(
    private val hikeFacade: HikeFacade,
    private val memberFacade: MemberFacade,
    private val identityFacade: IdentityFacade,
    private val notificationFacade: NotificationFacade,
    private val emailService: EmailService
) : CancelHike {
    override fun cancelHike(command: CancelHikeDto): Boolean {
        val byAdministrator = identityFacade.isAdministrator(command.cancelledBy)
        val affectedHikerIds = hikeFacade.cancelHike(command.hikeId, command.cancelledBy, command.reason, byAdministrator)
        val hike = hikeFacade.getHike(command.hikeId)
        val message = notificationFacade.composeCancellationNotice(hike.title, command.reason)
        affectedHikerIds.forEach { hikerId ->
            val hiker = memberFacade.getHiker(hikerId)
            emailService.send(hiker.email, message.subject, message.body)
        }
        return true
    }
}
