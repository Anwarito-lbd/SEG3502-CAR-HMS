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
        TODO("Implémentation du cas d'utilisation à venir")
    }
}
