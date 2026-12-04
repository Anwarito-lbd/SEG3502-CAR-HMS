package seg3102.carhms.contracts.steps

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import seg3102.carhms.application.dtos.queries.CancelHikeDto
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/** Définitions d'étapes du contrat cancel_hike.feature (UC08). */
class CancelHikeSteps(private val world: ContractWorld) {
    private var participants: List<Hiker> = emptyList()

    private fun cancel(by: UUID, reason: String) {
        val dto = CancelHikeDto(world.requireHike().id, by, reason)
        world.attempt { world.cancelHike.cancelHike(dto) }
    }

    @Étantdonné("""^une randonnée "([^"]+)" programmée le "([^"]+)"$""")
    fun randonneeProgrammee(title: String, date: String) {
        world.hike(title, SkillLevel.INTERMEDIATE, LocalDate.parse(date).atTime(LocalTime.of(9, 0)), 12)
    }

    @Et("""^(?:que )?cette randonnée compte (\d+) inscrits confirmés et (\d+) en liste d'attente$""")
    fun compteInscrits(confirmed: Int, waitlisted: Int) {
        val hike = world.requireHike()
        participants = world.registerParticipants(hike, confirmed + waitlisted)
        assertEquals(confirmed, hike.confirmedRegistrations().size)
        assertEquals(waitlisted, hike.waitlist().size)
    }

    @Quand("""^l'organisateur annule la randonnée avec le motif "([^"]+)"$""")
    fun organisateurAnnule(reason: String) = cancel(world.requireHike().organizerId, reason)

    @Quand("""^un administrateur annule la randonnée avec le motif "([^"]+)"$""")
    fun administrateurAnnule(reason: String) = cancel(world.administrator(), reason)

    @Quand("""^un randonneur non autorisé tente d'annuler la randonnée avec le motif "([^"]+)"$""")
    fun nonAutoriseAnnule(reason: String) = cancel(world.hiker("Intrus").id, reason)

    @Et("""^toutes les (\d+) inscriptions \(confirmées et liste d'attente\) passent au statut "(\w+)"$""")
    fun toutesInscriptions(count: Int, status: String) {
        val regs = world.requireHike().registrations
        assertEquals(count, regs.size)
        assertTrue(regs.all { it.status == RegistrationStatus.valueOf(status) })
    }

    @Et("""^un courriel d'annulation est envoyé aux (\d+) randonneurs précisant le motif "([^"]+)"$""")
    fun courrielAnnulation(count: Int, reason: String) {
        assertEquals(count, participants.count { p ->
            world.emailService.sentTo(p.email).any { it.body.contains(reason) }
        })
    }

    @Alors("""^la randonnée est annulée et tous les participants sont notifiés$""")
    fun annuleeEtNotifies() {
        world.assertSucceeded()
        assertEquals(HikeStatus.CANCELLED, world.requireHike().status)
        assertTrue(participants.all { world.emailService.sentTo(it.email).size == 1 })
    }

    @Alors("""^le système refuse l'annulation de la randonnée$""")
    fun refusAnnulation() {
        world.assertRejected("organisateur assigné ou un administrateur")
        assertTrue(world.requireHike().status != HikeStatus.CANCELLED)
    }

    @Et("""^aucun courriel d'annulation n'est envoyé$""")
    fun aucunCourriel() = assertTrue(world.emailService.sent.isEmpty())
}
