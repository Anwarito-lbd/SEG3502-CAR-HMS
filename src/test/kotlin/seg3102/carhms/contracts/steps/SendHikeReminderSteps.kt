package seg3102.carhms.contracts.steps

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import seg3102.carhms.application.dtos.queries.ReminderResultDto
import seg3102.carhms.application.dtos.queries.SendHikeReminderDto
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import seg3102.carhms.domain.notification.valueobjects.WeatherCondition
import seg3102.carhms.domain.notification.valueobjects.WeatherForecast
import java.time.LocalDate
import java.time.LocalTime

/** Définitions d'étapes du contrat send_hike_reminder.feature (UC09). */
class SendHikeReminderSteps(private val world: ContractWorld) {
    private var participants: List<Hiker> = emptyList()

    @Étantdonné("""^une randonnée "([^"]+)" planifiée le "(\S+) à (\S+)"$""")
    fun randonneePlanifiee(title: String, date: String, time: String) {
        world.hike(
            title, SkillLevel.INTERMEDIATE, LocalDate.parse(date).atTime(LocalTime.parse(time)), 12,
            trailName = "Sentier du Belvédère"
        )
    }

    @Et("""^(?:que )?(\d+) randonneurs ont une inscription confirmée$""")
    fun inscriptionsConfirmees(count: Int) {
        val hike = world.requireHike()
        val today = world.now()
        world.clock.setTo(hike.createdAt) // inscriptions faites avant la date limite
        participants = world.registerParticipants(hike, count)
        world.clock.setTo(today)
        assertEquals(count, hike.confirmedRegistrations().size)
    }

    @Étantdonné("""^(?:que )?le service météo prévoit "([^"]+)" au point de départ du sentier$""")
    fun meteoPrevoit(summary: String) {
        world.weatherService.forecast = WeatherForecast(WeatherCondition.RAIN, summary)
    }

    @Étantdonné("""^(?:que )?le service météorologique externe est indisponible \(erreur réseau\)$""")
    fun meteoIndisponible() {
        world.weatherService.unavailable = true
    }

    @Quand("""^le système déclenche l'envoi des rappels$""")
    fun declencheRappels() {
        world.attempt { world.sendHikeReminder.sendHikeReminder(SendHikeReminderDto(world.requireHike().id)) }
        world.assertSucceeded()
    }

    @Alors("""^(?:un courriel est envoyé aux|les) (\d+) (?:randonneurs confirmés|courriels de rappel sont tout de même expédiés aux participants)$""")
    fun courrielsEnvoyes(count: Int) {
        assertEquals(count, (world.lastResult as ReminderResultDto).emailsSentCount)
        assertEquals(count, participants.count { world.emailService.sentTo(it.email).size == 1 })
    }

    @Et("""^le courriel rappelle la date, l'heure, le sentier et le point de rassemblement$""")
    fun contenuRappel() {
        val hike = world.requireHike()
        val trail = world.trailRepository.find(hike.trailId)!!
        val body = world.emailService.sent.first().body
        assertTrue(body.contains(hike.schedule.startDateTime.toLocalDate().toString()))
        assertTrue(body.contains("09:00"))
        assertTrue(body.contains(trail.name))
        assertTrue(body.contains(trail.startLocation.toString()))
    }

    @Et("""^le courriel inclut un encadré d'avertissement météorologique de pluie$""")
    fun avertissementPluie() {
        assertTrue((world.lastResult as ReminderResultDto).weatherWarningIncluded)
        assertTrue(world.emailService.sent.all { it.body.contains("AVERTISSEMENT MÉTÉO") && it.body.contains("Pluie") })
    }

    @Et("""^les courriels ne contiennent pas d'avertissement météo$""")
    fun sansAvertissement() {
        assertFalse((world.lastResult as ReminderResultDto).weatherWarningIncluded)
        assertTrue(world.emailService.sent.none { it.body.contains("AVERTISSEMENT MÉTÉO") })
    }
}
