package seg3102.carhms.domain.member.entities

import seg3102.carhms.domain.common.DomainException
import java.time.LocalDateTime
import java.util.UUID

/**
 * Code d'invitation : racine de son propre agrégat (cycle de vie émis -> utilisé).
 * À usage unique et rattaché au courriel déclaré lors de l'adhésion au club.
 */
class InvitationCode(
    val code: String,
    val email: String,
    val issuedAt: LocalDateTime
) {
    var usedAt: LocalDateTime? = null
        private set
    var usedBy: UUID? = null
        private set

    val isUsed: Boolean get() = usedAt != null

    fun checkUsableBy(candidateEmail: String) {
        if (isUsed) throw DomainException("Le code d'invitation $code a déjà été utilisé")
        if (!email.equals(candidateEmail, ignoreCase = true)) {
            throw DomainException("Le code d'invitation $code n'a pas été émis pour ce courriel")
        }
    }

    fun markUsed(hikerId: UUID, at: LocalDateTime) {
        if (isUsed) throw DomainException("Le code d'invitation $code a déjà été utilisé")
        usedAt = at
        usedBy = hikerId
    }
}
