package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.GeoPointDto
import seg3102.carhms.application.dtos.queries.HikeDetailDto
import seg3102.carhms.application.dtos.queries.HikeSummaryDto
import seg3102.carhms.application.dtos.queries.MyRegistrationDto
import seg3102.carhms.application.dtos.queries.ParticipantDto
import seg3102.carhms.application.services.TrailRouteCatalog
import seg3102.carhms.application.usecases.ConsultHikes
import seg3102.carhms.domain.common.EntityNotFoundException
import seg3102.carhms.domain.hike.entities.Hike
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.identity.facade.IdentityFacade
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.trail.facade.TrailFacade
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

class ConsultHikesImpl(
    private val hikeFacade: HikeFacade,
    private val memberFacade: MemberFacade,
    private val trailFacade: TrailFacade,
    private val identityFacade: IdentityFacade,
    private val trailRouteCatalog: TrailRouteCatalog,
    private val clock: Clock
) : ConsultHikes {
    override fun detail(hikeId: UUID, viewerId: UUID?): HikeDetailDto {
        val hike = hikeFacade.getHike(hikeId)
        val registration = viewerId?.let { hike.activeRegistrationOf(it) }
        val administrator = viewerId?.let { identityFacade.isAdministrator(it) } == true
        val organizer = viewerId != null && viewerId == hike.organizerId
        val publicCatalog = hike.status == HikeStatus.OPEN || hike.status == HikeStatus.FULL
        if (!publicCatalog && !administrator && !organizer && registration == null &&
            viewerId?.let { hike.registrations.any { reg -> reg.hikerId == it } } != true
        ) {
            throw EntityNotFoundException("Randonnée introuvable : $hikeId")
        }
        val trail = trailFacade.getTrail(hike.trailId)
        val organizerHiker = memberFacade.getHiker(hike.organizerId)
        val now = LocalDateTime.now(clock)
        val canCancel = (organizer || administrator) &&
            hike.status != HikeStatus.CANCELLED &&
            hike.status != HikeStatus.COMPLETED &&
            now.isBefore(hike.schedule.startDateTime)
        val participants = if (organizer || administrator) {
            hike.registrations.map { reg ->
                ParticipantDto(reg.hikerId, memberFacade.getHiker(reg.hikerId).fullName, reg.status)
            }
        } else {
            null
        }
        return HikeDetailDto(
            id = hike.id,
            title = hike.title,
            description = hike.description,
            trailId = hike.trailId,
            trailName = trail.name,
            organizerId = hike.organizerId,
            organizerName = organizerHiker.fullName,
            startDateTime = hike.schedule.startDateTime,
            plannedDurationMinutes = hike.schedule.plannedDurationMinutes,
            registrationDeadline = hike.schedule.registrationDeadline,
            difficulty = hike.difficulty,
            capacity = hike.capacity,
            remainingSeats = hike.remainingSeats(),
            status = hike.status,
            meetingLatitude = hike.meetingPoint?.latitude,
            meetingLongitude = hike.meetingPoint?.longitude,
            route = trailRouteCatalog.routeOf(hike.trailId).map { GeoPointDto(it.latitude, it.longitude) },
            viewerRegistration = registration?.status,
            canCancelHike = canCancel,
            participants = participants
        )
    }

    override fun mine(hikerId: UUID): List<MyRegistrationDto> =
        hikeFacade.findAll()
            .flatMap { hike ->
                hike.registrations.filter { it.hikerId == hikerId }.map { reg ->
                    MyRegistrationDto(
                        hikeId = hike.id,
                        title = hike.title,
                        trailName = trailFacade.getTrail(hike.trailId).name,
                        startDateTime = hike.schedule.startDateTime,
                        status = reg.status,
                        hikeStatus = hike.status
                    )
                }
            }
            .sortedBy { it.startDateTime }

    override fun manageable(callerId: UUID): List<HikeSummaryDto> {
        val administrator = identityFacade.isAdministrator(callerId)
        return hikeFacade.findAll()
            .filter { administrator || it.organizerId == callerId }
            .sortedBy { it.schedule.startDateTime }
            .map { summaryOf(it) }
    }

    private fun summaryOf(hike: Hike): HikeSummaryDto {
        val trail = trailFacade.getTrail(hike.trailId)
        val organizer = memberFacade.getHiker(hike.organizerId)
        return HikeSummaryDto(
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
