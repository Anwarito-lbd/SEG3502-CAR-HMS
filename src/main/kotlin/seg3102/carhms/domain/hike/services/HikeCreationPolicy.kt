package seg3102.carhms.domain.hike.services

import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.hike.valueobjects.HikeSchedule
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.trail.entities.Trail
import java.time.LocalDateTime

/**
 * Service de domaine : règles de création d'une randonnée qui impliquent plusieurs agrégats
 * (Hike, Trail, Hiker/LeaderCertification).
 */
class HikeCreationPolicy {
    fun check(schedule: HikeSchedule, now: LocalDateTime, trail: Trail, organizer: Hiker) {
        if (!schedule.startDateTime.isAfter(now)) {
            throw DomainException("La randonnée doit débuter dans le futur")
        }
        if (!trail.isHikingPermitted) {
            throw DomainException("La randonnée n'est pas permise sur le sentier ${trail.name}")
        }
        if (!trail.isOpenForHikingOn(schedule.startDateTime.toLocalDate())) {
            throw DomainException("La date de la randonnée est hors de la saison d'ouverture du sentier ${trail.name}")
        }
        if (!organizer.hasActiveMembership()) {
            throw DomainException("L'organisateur doit avoir une adhésion active")
        }
        val certification = organizer.certification
            ?: throw DomainException("L'organisateur ne possède pas de certification de chef de randonnée")
        if (!certification.isValidOn(schedule.startDateTime.toLocalDate())) {
            throw DomainException("La certification de l'organisateur sera expirée à la date de la randonnée")
        }
        if (!certification.allowsDifficulty(trail.difficulty)) {
            throw DomainException("La difficulté du sentier dépasse le niveau certifié de l'organisateur")
        }
    }
}
