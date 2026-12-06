package seg3102.carhms.infrastructure.web

import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3102.carhms.application.dtos.queries.CancelHikeDto
import seg3102.carhms.application.dtos.queries.CancelSignUpDto
import seg3102.carhms.application.dtos.queries.CreateHikeDto
import seg3102.carhms.application.dtos.queries.HikeDetailDto
import seg3102.carhms.application.dtos.queries.HikeSummaryDto
import seg3102.carhms.application.dtos.queries.SignUpForHikeDto
import seg3102.carhms.application.dtos.queries.SignUpResultDto
import seg3102.carhms.application.usecases.AccountView
import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.application.usecases.CancelHike
import seg3102.carhms.application.usecases.CancelSignUp
import seg3102.carhms.application.usecases.ConsultHikes
import seg3102.carhms.application.usecases.CreateHike
import seg3102.carhms.application.usecases.ListTrails
import seg3102.carhms.application.usecases.SignUpForHike
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/hikes")
class HikeController(
    private val browseHikes: BrowseHikes,
    private val consultHikes: ConsultHikes,
    private val createHike: CreateHike,
    private val signUpForHike: SignUpForHike,
    private val cancelSignUp: CancelSignUp,
    private val cancelHike: CancelHike,
    private val accountView: AccountView,
    private val currentUser: CurrentUser
) {
    @GetMapping
    fun browse(
        @RequestParam(required = false) trailName: String?,
        @RequestParam(required = false) date: LocalDate?,
        @RequestParam(required = false) difficulty: SkillLevel?
    ): List<HikeSummaryDto> {
        val connectedHikerId = currentUser.optionalId()?.let { id ->
            accountView.me(id).hiker?.id
        }
        return browseHikes.browseHikes(
            BrowseHikesQueryDto(
                trailName = trailName?.takeIf { it.isNotBlank() },
                date = date,
                difficulty = difficulty,
                connectedHikerId = connectedHikerId
            )
        )
    }

    @GetMapping("/{id}")
    fun detail(@PathVariable id: UUID): HikeDetailDto = consultHikes.detail(id, currentUser.optionalId())

    @PostMapping
    fun create(@RequestBody body: CreateHikeRequest): HikeDetailDto {
        val organizerId = currentUser.id()
        val hikeId = createHike.createHike(
            CreateHikeDto(
                organizerId = organizerId,
                trailId = body.trailId,
                title = body.title.trim(),
                description = body.description.trim(),
                startDateTime = body.startDateTime,
                plannedDurationMinutes = body.plannedDurationMinutes,
                registrationDeadline = body.registrationDeadline,
                capacity = body.capacity,
                meetingPointLatitude = body.meetingPointLatitude,
                meetingPointLongitude = body.meetingPointLongitude
            )
        )
        return consultHikes.detail(hikeId, organizerId)
    }

    @PostMapping("/{id}/sign-up")
    fun signUp(@PathVariable id: UUID): SignUpResultDto =
        signUpForHike.signUpForHike(SignUpForHikeDto(currentUser.id(), id))

    @DeleteMapping("/{id}/sign-up")
    fun cancelRegistration(@PathVariable id: UUID): Boolean =
        cancelSignUp.cancelSignUp(CancelSignUpDto(currentUser.id(), id))

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID, @RequestBody body: CancelHikeRequest): Boolean =
        cancelHike.cancelHike(CancelHikeDto(id, currentUser.id(), body.reason.trim()))
}

@RestController
@RequestMapping("/api/trails")
class TrailController(private val listTrails: ListTrails) {
    @GetMapping
    fun trails() = listTrails.listTrails()
}

@RestController
class HealthController {
    @GetMapping("/api/health")
    fun health() = mapOf("status" to "ok")
}
