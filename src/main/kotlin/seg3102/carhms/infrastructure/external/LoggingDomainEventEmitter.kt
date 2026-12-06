package seg3102.carhms.infrastructure.external

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.domain.common.DomainEvent

@Component
class LoggingDomainEventEmitter : DomainEventEmitter {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun emit(event: DomainEvent) {
        log.info("Événement {} ({})", event::class.simpleName, event.eventId)
    }
}
