package seg3102.carhms.domain.hike.valueobjects

import java.time.LocalDateTime
import java.util.UUID

/** Motif et auteur de l'annulation d'une randonnée (objet-valeur). */
data class CancellationInfo(
    val reason: String,
    val cancelledBy: UUID,
    val cancelledAt: LocalDateTime
)
