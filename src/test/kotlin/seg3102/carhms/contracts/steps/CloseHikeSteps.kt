package seg3102.carhms.contracts.steps

import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import seg3102.carhms.application.dtos.queries.CancelSignUpDto
import seg3102.carhms.application.dtos.queries.CloseHikeDto
import seg3102.carhms.application.dtos.queries.SignUpForHikeDto
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDateTime

/** Définitions d'étapes du contrat close_hike.feature (UC02). */
class CloseHikeSteps(private val world: ContractWorld) {
    private var participants: List<Hiker> = emptyList()
    private var waitlisted: List<Hiker> = emptyList()

    @Étantdonné("""^une randonnée avec la date limite d'inscription "([^"]+)"$""")
    fun randonneeAvecDateLimite(deadline: String) {
        val limit = LocalDateTime.parse(deadline)
        val hike = world.hike("Sortie d'automne", SkillLevel.INTERMEDIATE, limit.plusDays(2), 10, limit)
        participants = world.registerParticipants(hike, 3)
    }

    @Étantdonné("""^une randonnée complète avec (\d+) randonneurs en liste d'attente et la date limite "([^"]+)"$""")
    fun randonneeCompleteAvecAttente(count: Int, deadline: String) {
        val limit = LocalDateTime.parse(deadline)
        val hike = world.hike("Sortie complète", SkillLevel.INTERMEDIATE, limit.plusDays(2), 4, limit)
        participants = world.registerParticipants(hike, 4)
        waitlisted = world.registerParticipants(hike, count, "Attente")
        assertEquals(count, hike.waitlist().size)
    }

    @Quand("""^l'heure système atteint "([^"]+)"$""")
    fun heureSystemeAtteint(dateTime: String) {
        world.clock.setTo(LocalDateTime.parse(dateTime))
        // Le planificateur d'arrière-plan déclenche la fermeture (closedBy = null : processus système)
        world.attempt { world.closeHike.closeHike(CloseHikeDto(world.requireHike().id, null)) }
        world.assertSucceeded()
    }

    @Et("""^aucune nouvelle inscription n'est autorisée$""")
    fun aucuneNouvelleInscription() {
        val newcomer = world.hiker("Nouveau")
        world.attempt { world.signUpForHike.signUpForHike(SignUpForHikeDto(newcomer.id, world.requireHike().id)) }
        world.assertRejected("fermée")
    }

    @Et("""^aucune annulation d'inscription n'est plus acceptée$""")
    fun aucuneAnnulation() {
        world.attempt { world.cancelSignUp.cancelSignUp(CancelSignUpDto(participants.first().id, world.requireHike().id)) }
        world.assertRejected("fermée")
        assertEquals(3, world.requireHike().confirmedRegistrations().size)
    }

    @Et("""^les (\d+) inscriptions en liste d'attente passent au statut "(\w+)"$""")
    fun inscriptionsAttenteExpirees(count: Int, status: String) {
        val ids = waitlisted.map { it.id }.toSet()
        val regs = world.requireHike().registrations.filter { it.hikerId in ids }
        assertEquals(count, regs.size)
        assertTrue(regs.all { it.status == RegistrationStatus.valueOf(status) })
    }

    @Et("""^les (\d+) randonneurs en liste d'attente sont avisés par courriel$""")
    fun avisesParCourriel(count: Int) {
        assertEquals(count, waitlisted.count { world.emailService.sentTo(it.email).size == 1 })
        assertEquals(count, world.emailService.sent.size)
    }
}
