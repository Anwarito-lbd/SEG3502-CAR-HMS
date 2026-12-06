package seg3102.carhms.application.usecases.implementation

import seg3102.carhms.application.dtos.queries.CloseBatchDto
import seg3102.carhms.application.dtos.queries.CloseHikeDto
import seg3102.carhms.application.dtos.queries.ReminderBatchDto
import seg3102.carhms.application.dtos.queries.ReminderResultDto
import seg3102.carhms.application.dtos.queries.SendHikeReminderDto
import seg3102.carhms.application.usecases.CloseHike
import seg3102.carhms.application.usecases.ScheduledHikeMaintenance
import seg3102.carhms.application.usecases.SendHikeReminder
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class ScheduledHikeMaintenanceImpl(
    private val hikeFacade: HikeFacade,
    private val closeHike: CloseHike,
    private val sendHikeReminder: SendHikeReminder,
    private val clock: Clock
) : ScheduledHikeMaintenance {
    override fun closeDueHikes(): CloseBatchDto {
        val now = LocalDateTime.now(clock)
        val closed = mutableListOf<UUID>()
        val failures = mutableListOf<String>()
        hikeFacade.findAll()
            .filter { it.status == HikeStatus.OPEN || it.status == HikeStatus.FULL }
            .filter { it.schedule.isDeadlinePassed(now) }
            .forEach { hike ->
                try {
                    closeHike.closeHike(CloseHikeDto(hike.id, null))
                    closed.add(hike.id)
                } catch (ex: RuntimeException) {
                    failures.add("${hike.title} : ${ex.message}")
                }
            }
        return CloseBatchDto(closed, failures)
    }

    override fun sendDueReminders(): ReminderBatchDto {
        val tomorrow = LocalDate.now(clock).plusDays(1)
        val results = mutableListOf<ReminderResultDto>()
        val failures = mutableListOf<String>()
        hikeFacade.findAll()
            .filter { it.status != HikeStatus.CANCELLED && it.reminderSentAt == null && it.isScheduledOn(tomorrow) }
            .forEach { hike ->
                try {
                    results.add(sendHikeReminder.sendHikeReminder(SendHikeReminderDto(hike.id)))
                } catch (ex: RuntimeException) {
                    failures.add("${hike.title} : ${ex.message}")
                }
            }
        return ReminderBatchDto(results, failures)
    }
}
