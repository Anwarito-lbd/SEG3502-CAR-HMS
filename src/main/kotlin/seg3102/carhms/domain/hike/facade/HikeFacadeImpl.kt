package seg3102.carhms.domain.hike.facade

import seg3102.carhms.application.dtos.queries.CreateHikeDto
import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.common.EntityNotFoundException
import seg3102.carhms.domain.hike.entities.Hike
import seg3102.carhms.domain.hike.events.HikeBecameFull
import seg3102.carhms.domain.hike.events.HikeCancelled
import seg3102.carhms.domain.hike.events.HikeClosed
import seg3102.carhms.domain.hike.events.HikeCreated
import seg3102.carhms.domain.hike.events.HikeReminderSent
import seg3102.carhms.domain.hike.events.HikeReopened
import seg3102.carhms.domain.hike.events.HikerPromotedFromWaitlist
import seg3102.carhms.domain.hike.events.HikerWaitlisted
import seg3102.carhms.domain.hike.events.RegistrationCancelled
import seg3102.carhms.domain.hike.events.RegistrationConfirmed
import seg3102.carhms.domain.hike.factories.HikeFactory
import seg3102.carhms.domain.hike.repositories.HikeRepository
import seg3102.carhms.domain.hike.services.HikeCreationPolicy
import seg3102.carhms.domain.hike.services.SignUpEligibilityPolicy
import seg3102.carhms.domain.hike.valueobjects.HikeSchedule
import seg3102.carhms.domain.hike.valueobjects.HikeSearchCriteria
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.hike.valueobjects.MeetingPoint
import seg3102.carhms.domain.hike.valueobjects.RegistrationOutcome
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.hike.valueobjects.SignUpCancellationOutcome
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.trail.entities.Trail
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

class HikeFacadeImpl(
    private val hikeRepository: HikeRepository,
    private val hikeFactory: HikeFactory,
    private val eventEmitter: DomainEventEmitter,
    private val clock: Clock,
    private val creationPolicy: HikeCreationPolicy = HikeCreationPolicy(),
    private val eligibilityPolicy: SignUpEligibilityPolicy = SignUpEligibilityPolicy()
) : HikeFacade {

    private fun now(): LocalDateTime = LocalDateTime.now(clock)

    override fun createHike(hikeInfo: CreateHikeDto, trail: Trail, organizer: Hiker): UUID {
        val now = now()
        val schedule = HikeSchedule(
            hikeInfo.startDateTime, hikeInfo.plannedDurationMinutes, hikeInfo.registrationDeadline
        )
        creationPolicy.check(schedule, now, trail, organizer)
        val hike = hikeFactory.createHike(
            organizerId = organizer.id,
            trailId = trail.id,
            difficulty = trail.difficulty,
            title = hikeInfo.title,
            description = hikeInfo.description,
            schedule = schedule,
            capacity = hikeInfo.capacity,
            createdAt = now,
            meetingPoint = meetingPointOf(hikeInfo)
        )
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCreated(hike.id, hike.organizerId, hike.trailId, now))
        return hike.id
    }

    override fun signUpHiker(hikeId: UUID, hiker: Hiker): RegistrationOutcome {
        val now = now()
        val hike = getHike(hikeId)
        eligibilityPolicy.check(hiker, hike)
        val registration = hikeFactory.createRegistration(hiker.id, now)
        val outcome = hike.register(registration, now)
        hikeRepository.save(hike)
        if (registration.status == RegistrationStatus.CONFIRMED) {
            eventEmitter.emit(RegistrationConfirmed(hike.id, registration.id, hiker.id, now))
        } else {
            eventEmitter.emit(HikerWaitlisted(hike.id, registration.id, hiker.id, outcome.waitlistPosition ?: 0, now))
        }
        if (outcome.hikeBecameFull) eventEmitter.emit(HikeBecameFull(hike.id, now))
        return outcome
    }

    override fun cancelSignUp(hikeId: UUID, hikerId: UUID): SignUpCancellationOutcome {
        val now = now()
        val hike = getHike(hikeId)
        val outcome = hike.cancelRegistration(hikerId, now)
        hikeRepository.save(hike)
        eventEmitter.emit(RegistrationCancelled(hike.id, outcome.cancelled.id, hikerId, now))
        outcome.promoted?.let {
            eventEmitter.emit(HikerPromotedFromWaitlist(hike.id, it.id, it.hikerId, now))
        }
        if (outcome.hikeReopened) eventEmitter.emit(HikeReopened(hike.id, now))
        return outcome
    }

    override fun closeHike(hikeId: UUID, closedBy: UUID?): List<UUID> {
        val now = now()
        val hike = getHike(hikeId)
        val expired = hike.close(closedBy, now)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeClosed(hike.id, closedBy, expired.map { it.id }, now))
        return expired.map { it.hikerId }
    }

    override fun cancelHike(hikeId: UUID, cancelledBy: UUID, reason: String, byAdministrator: Boolean): List<UUID> {
        val now = now()
        val hike = getHike(hikeId)
        val affected = hike.cancel(reason, cancelledBy, byAdministrator, now)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCancelled(hike.id, cancelledBy, reason, affected.map { it.id }, now))
        return affected.map { it.hikerId }
    }

    override fun findAll(): List<Hike> = hikeRepository.findAll()

    override fun findOpenHikes(criteria: HikeSearchCriteria): List<Hike> =
        hikeRepository.findAll()
            .asSequence()
            .filter { it.status == HikeStatus.OPEN || it.status == HikeStatus.FULL }
            .filter { criteria.trailIds == null || it.trailId in criteria.trailIds }
            .filter { criteria.date == null || it.isScheduledOn(criteria.date) }
            .filter { criteria.difficulty == null || it.difficulty == criteria.difficulty }
            .filter { criteria.hikerSkillLevel == null || criteria.hikerSkillLevel.canAttempt(it.difficulty) }
            .sortedBy { it.schedule.startDateTime }
            .toList()

    override fun getHike(hikeId: UUID): Hike =
        hikeRepository.find(hikeId) ?: throw EntityNotFoundException("Randonnée introuvable : $hikeId")

    override fun recordReminderSent(hikeId: UUID): Hike {
        val now = now()
        val hike = getHike(hikeId)
        hike.markReminderSent(now)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeReminderSent(hike.id, now))
        return hike
    }

    private fun meetingPointOf(hikeInfo: CreateHikeDto): MeetingPoint? {
        val latitude = hikeInfo.meetingPointLatitude
        val longitude = hikeInfo.meetingPointLongitude
        if (latitude == null && longitude == null) return null
        if (latitude == null || longitude == null) {
            throw DomainException("Le point de rencontre doit avoir une latitude et une longitude")
        }
        return try {
            MeetingPoint(latitude, longitude)
        } catch (ex: IllegalArgumentException) {
            throw DomainException(ex.message ?: "Point de rencontre invalide")
        }
    }
}
