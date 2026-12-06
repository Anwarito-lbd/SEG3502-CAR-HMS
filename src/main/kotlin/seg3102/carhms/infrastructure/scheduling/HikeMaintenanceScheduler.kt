package seg3102.carhms.infrastructure.scheduling

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3102.carhms.application.usecases.ScheduledHikeMaintenance

@Component
class HikeMaintenanceScheduler(private val maintenance: ScheduledHikeMaintenance) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(
        fixedDelayString = "\${carhms.scheduler.delay-ms:300000}",
        initialDelayString = "\${carhms.scheduler.initial-delay-ms:300000}"
    )
    fun tick() {
        val closed = maintenance.closeDueHikes()
        val reminders = maintenance.sendDueReminders()
        log.info(
            "Planificateur : {} randonnée(s) fermée(s), {} rappel(s), {} échec(s)",
            closed.closedHikeIds.size,
            reminders.results.size,
            closed.failures.size + reminders.failures.size
        )
    }
}
