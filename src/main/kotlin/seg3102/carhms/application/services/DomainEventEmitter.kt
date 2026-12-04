package seg3102.carhms.application.services

import seg3102.carhms.domain.common.DomainEvent

/** Émetteur des événements de domaine (implémenté par un stub dans les tests au livrable 2). */
interface DomainEventEmitter {
    fun emit(event: DomainEvent)
}
