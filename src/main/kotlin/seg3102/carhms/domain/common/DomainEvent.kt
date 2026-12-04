package seg3102.carhms.domain.common

import java.time.LocalDateTime
import java.util.UUID

/**
 * Événement de domaine : trace d'un changement d'état survenu dans un agrégat.
 * Chaque changement d'état décrit dans les postconditions d'un cas d'utilisation
 * produit un événement émis par la façade du sous-domaine concerné.
 */
interface DomainEvent {
    val eventId: UUID
    val occurredOn: LocalDateTime
}
