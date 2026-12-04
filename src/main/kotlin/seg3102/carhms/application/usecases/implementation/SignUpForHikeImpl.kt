package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.SignUpForHikeDto
import seg3102.carhms.application.dtos.queries.SignUpResultDto
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.usecases.SignUpForHike
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.notification.facade.NotificationFacade

/** UC03 S'inscrire à une randonnée. */
class SignUpForHikeImpl(
    private val hikeFacade: HikeFacade,
    private val memberFacade: MemberFacade,
    private val notificationFacade: NotificationFacade,
    private val emailService: EmailService
) : SignUpForHike {
    override fun signUpForHike(command: SignUpForHikeDto): SignUpResultDto {
        val hiker = memberFacade.getHiker(command.hikerId)
        val outcome = hikeFacade.signUpHiker(command.hikeId, hiker)
        val hike = hikeFacade.getHike(command.hikeId)
        val message = if (outcome.registration.status == RegistrationStatus.CONFIRMED) {
            notificationFacade.composeSignUpConfirmation(hike.title)
        } else {
            notificationFacade.composeWaitlistNotice(hike.title, outcome.waitlistPosition ?: 0)
        }
        emailService.send(hiker.email, message.subject, message.body)
        return SignUpResultDto(
            registrationId = outcome.registration.id,
            status = outcome.registration.status,
            waitlistPosition = outcome.waitlistPosition,
            message = message.body
        )
    }
}
