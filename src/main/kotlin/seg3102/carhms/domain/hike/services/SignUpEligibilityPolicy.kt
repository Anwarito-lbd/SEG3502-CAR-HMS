package seg3102.carhms.domain.hike.services

import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.hike.entities.Hike
import seg3102.carhms.domain.member.entities.Hiker

/**
 * Service de domaine : admissibilité d'un randonneur à une randonnée
 * (adhésion ACTIVE et règle D <= L + 1).
 */
class SignUpEligibilityPolicy {
    fun check(hiker: Hiker, hike: Hike) {
        if (!hiker.hasActiveMembership()) {
            throw DomainException("L'adhésion du randonneur n'est pas active (${hiker.membershipStatus})")
        }
        if (!hiker.skillLevel.canAttempt(hike.difficulty)) {
            throw DomainException("La difficulté de la randonnée dépasse le niveau autorisé du randonneur")
        }
    }
}
