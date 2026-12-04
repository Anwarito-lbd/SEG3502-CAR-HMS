package seg3102.carhms.domain.member.entities

import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.util.UUID

/**
 * Certification de chef de randonnée (entité interne à l'agrégat Hiker).
 * Identifiée par son numéro de certificat ; approuvée par un administrateur.
 */
class LeaderCertification(
    val certificateNumber: String,
    val issueDate: LocalDate,
    val expirationDate: LocalDate,
    val maxOrganizerLevel: SkillLevel,
    val approvedBy: UUID
) {
    init {
        if (certificateNumber.isBlank()) throw DomainException("Le numéro de certificat est obligatoire")
        if (!expirationDate.isAfter(issueDate)) {
            throw DomainException("La date d'expiration doit suivre la date de délivrance")
        }
    }

    fun isValidOn(date: LocalDate): Boolean = !date.isBefore(issueDate) && !date.isAfter(expirationDate)

    fun allowsDifficulty(difficulty: SkillLevel): Boolean = maxOrganizerLevel.covers(difficulty)
}
