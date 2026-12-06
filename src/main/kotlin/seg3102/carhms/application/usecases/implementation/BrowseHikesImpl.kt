package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3102.carhms.application.dtos.queries.HikeSummaryDto
import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.hike.valueobjects.HikeSearchCriteria
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.trail.facade.TrailFacade

/** UC05 Parcourir les randonnées (requête sans changement d'état). */
class BrowseHikesImpl(
    private val hikeFacade: HikeFacade,
    private val memberFacade: MemberFacade,
    private val trailFacade: TrailFacade
) : BrowseHikes {
    override fun browseHikes(query: BrowseHikesQueryDto): List<HikeSummaryDto> {
        val hikerSkill = query.connectedHikerId?.let { memberFacade.getHiker(it).skillLevel }
        val trailIds = query.trailName?.let { trailFacade.findTrailIdsByName(it) }
        val criteria = HikeSearchCriteria(trailIds, query.date, query.difficulty, hikerSkill)
        return hikeFacade.findOpenHikes(criteria).map { hike ->
            val trail = trailFacade.getTrail(hike.trailId)
            val organizer = memberFacade.getHiker(hike.organizerId)
            HikeSummaryDto(
                id = hike.id,
                title = hike.title,
                description = hike.description,
                trailName = trail.name,
                organizerName = organizer.fullName,
                startDateTime = hike.schedule.startDateTime,
                difficulty = hike.difficulty,
                remainingSeats = hike.remainingSeats(),
                status = hike.status,
                trailId = hike.trailId,
                meetingLatitude = hike.meetingPoint?.latitude,
                meetingLongitude = hike.meetingPoint?.longitude,
                registrationDeadline = hike.schedule.registrationDeadline,
                capacity = hike.capacity,
                reminderSent = hike.reminderSentAt != null
            )
        }
    }
}
