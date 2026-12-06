package seg3102.carhms.domain.hike.facade

import seg3102.carhms.application.dtos.queries.CreateHikeDto
import seg3102.carhms.domain.hike.entities.Hike
import seg3102.carhms.domain.hike.valueobjects.HikeSearchCriteria
import seg3102.carhms.domain.hike.valueobjects.RegistrationOutcome
import seg3102.carhms.domain.hike.valueobjects.SignUpCancellationOutcome
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.trail.entities.Trail
import java.util.UUID

/** Façade du sous-domaine cœur Gestion des randonnées & inscriptions. */
interface HikeFacade {
    fun createHike(hikeInfo: CreateHikeDto, trail: Trail, organizer: Hiker): UUID
    fun signUpHiker(hikeId: UUID, hiker: Hiker): RegistrationOutcome
    fun cancelSignUp(hikeId: UUID, hikerId: UUID): SignUpCancellationOutcome
    fun closeHike(hikeId: UUID, closedBy: UUID?): List<UUID>
    fun cancelHike(hikeId: UUID, cancelledBy: UUID, reason: String, byAdministrator: Boolean): List<UUID>
    fun findOpenHikes(criteria: HikeSearchCriteria): List<Hike>
    fun findAll(): List<Hike>
    fun getHike(hikeId: UUID): Hike
    fun recordReminderSent(hikeId: UUID): Hike
}
