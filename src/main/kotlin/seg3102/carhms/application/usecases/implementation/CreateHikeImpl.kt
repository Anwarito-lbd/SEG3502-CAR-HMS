package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.CreateHikeDto
import seg3102.carhms.application.usecases.CreateHike
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.trail.facade.TrailFacade
import java.util.UUID

/** UC01 Créer une randonnée. */
class CreateHikeImpl(
    private val hikeFacade: HikeFacade,
    private val memberFacade: MemberFacade,
    private val trailFacade: TrailFacade
) : CreateHike {
    override fun createHike(command: CreateHikeDto): UUID {
        val trail = trailFacade.getTrail(command.trailId)
        val organizer = memberFacade.getHiker(command.organizerId)
        return hikeFacade.createHike(command, trail, organizer)
    }
}
