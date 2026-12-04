package seg3102.carhms.domain.member.services

import seg3102.carhms.domain.common.DomainException
import java.time.LocalDate
import java.time.Period

/**
 * Service de domaine : la décharge de responsabilité doit être acceptée ;
 * pour un membre de moins de 18 ans, le nom d'un tuteur légal est obligatoire.
 */
class LiabilityWaiverPolicy {
    fun check(dateOfBirth: LocalDate, waiverAccepted: Boolean, legalGuardianName: String?, today: LocalDate) {
        if (!waiverAccepted) throw DomainException("La décharge de responsabilité doit être acceptée")
        if (isMinor(dateOfBirth, today) && legalGuardianName.isNullOrBlank()) {
            throw DomainException("Un membre mineur doit indiquer le nom de son tuteur légal")
        }
    }

    fun isMinor(dateOfBirth: LocalDate, today: LocalDate): Boolean =
        Period.between(dateOfBirth, today).years < ADULT_AGE

    companion object {
        const val ADULT_AGE = 18
    }
}
