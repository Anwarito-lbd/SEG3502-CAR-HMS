package seg3102.carhms.infrastructure.web

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.dtos.queries.CloseHikeDto
import seg3102.carhms.application.dtos.queries.RegisterCertificationDto
import seg3102.carhms.application.dtos.queries.SendHikeReminderDto
import seg3102.carhms.application.dtos.queries.TrailUsageReportQuery
import seg3102.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3102.carhms.application.usecases.CloseHike
import seg3102.carhms.application.usecases.ConsultHikes
import seg3102.carhms.application.usecases.GenerateTrailUsageReport
import seg3102.carhms.application.usecases.ListHikers
import seg3102.carhms.application.usecases.OpenAccount
import seg3102.carhms.application.usecases.ScheduledHikeMaintenance
import seg3102.carhms.application.usecases.SendHikeReminder
import seg3102.carhms.application.usecases.UpdateHiker
import seg3102.carhms.domain.common.DomainException
import seg3102.carhms.infrastructure.external.OpenMeteoWeatherService
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/admin")
class AdminController(
    private val currentUser: CurrentUser,
    private val consultHikes: ConsultHikes,
    private val listHikers: ListHikers,
    private val updateHiker: UpdateHiker,
    private val openAccount: OpenAccount,
    private val closeHike: CloseHike,
    private val sendHikeReminder: SendHikeReminder,
    private val maintenance: ScheduledHikeMaintenance,
    private val reports: GenerateTrailUsageReport,
    private val weather: OpenMeteoWeatherService
) {
    @GetMapping("/hikes")
    fun hikes() = consultHikes.manageable(currentUser.id())

    @PostMapping("/hikes/{id}/close")
    fun closeOne(@PathVariable id: UUID) = closeHike.closeHike(CloseHikeDto(id, currentUser.id()))

    @PostMapping("/hikes/{id}/reminder")
    fun remindOne(@PathVariable id: UUID) = sendHikeReminder.sendHikeReminder(SendHikeReminderDto(id))

    @PostMapping("/maintenance/close-due")
    fun closeDue() = maintenance.closeDueHikes()

    @PostMapping("/maintenance/send-reminders")
    fun remindDue() = maintenance.sendDueReminders()

    @GetMapping("/hikers")
    fun hikers() = listHikers.listHikers(currentUser.id())

    @PutMapping("/hikers/{id}/membership")
    fun membership(@PathVariable id: UUID, @RequestBody body: MembershipRequest) =
        updateHiker.updateMembershipStatus(UpdateMembershipStatusDto(id, body.status, currentUser.id()))

    @PostMapping("/hikers/{id}/certification")
    fun certification(@PathVariable id: UUID, @RequestBody body: CertificationRequest): Boolean {
        val recorded = updateHiker.registerLeaderCertification(
            RegisterCertificationDto(
                hikerId = id,
                certificateNumber = body.certificateNumber.trim(),
                issueDate = body.issueDate,
                expirationDate = body.expirationDate,
                maxOrganizerLevel = body.maxOrganizerLevel,
                approvedBy = currentUser.id()
            )
        )
        openAccount.grantOrganizer(id)
        return recorded
    }

    @GetMapping("/reports/trail-usage")
    fun report(
        @RequestParam trailId: String,
        @RequestParam periodStart: LocalDate,
        @RequestParam periodEnd: LocalDate
    ) = reports.generate(TrailUsageReportQuery(trailId, periodStart, periodEnd, currentUser.id()))

    @GetMapping("/weather")
    fun weather() = mapOf("baseUrl" to weather.baseUrl, "defaultBaseUrl" to weather.defaultBaseUrl)

    @PutMapping("/weather")
    fun updateWeather(@RequestBody body: WeatherUrlRequest): Map<String, String> {
        val url = body.baseUrl.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw DomainException("L'adresse du service météo doit commencer par http:// ou https://")
        }
        weather.baseUrl = url
        return mapOf("baseUrl" to weather.baseUrl)
    }

    @PostMapping("/weather/reset")
    fun resetWeather(): Map<String, String> {
        weather.baseUrl = weather.defaultBaseUrl
        return mapOf("baseUrl" to weather.baseUrl)
    }
}
