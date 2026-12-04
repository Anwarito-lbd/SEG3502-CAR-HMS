package seg3102.carhms.contracts.steps

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import seg3102.carhms.application.dtos.queries.CancelSignUpDto
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.member.valueobjects.SkillLevel

/** Définitions d'étapes du contrat cancel_sign_up.feature (UC04). */
class CancelSignUpSteps(private val world: ContractWorld) {

    private fun cancel(hikerName: String) {
        val dto = CancelSignUpDto(world.hikers[hikerName]!!.id, world.requireHike().id)
        world.attempt { world.cancelSignUp.cancelSignUp(dto) }
    }

    @Étantdonné("""^une randonnée "([^"]+)" dont la date limite d'inscription est dans (\d+) jours$""")
    fun randonneeDateLimiteDans(title: String, days: Long) {
        val deadline = world.now().plusDays(days)
        world.hike(title, SkillLevel.INTERMEDIATE, deadline.plusDays(2), 10, deadline)
    }

    @Étantdonné("""^(?:que )?la randonnée (?:est|était) "FULL" (?:avec (\d+) places prises|sans aucun randonneur en liste d'attente)$""")
    fun randonneeFull(places: Int?) {
        val hike = world.requireHike()
        world.registerParticipants(hike, places ?: hike.capacity)
        assertEquals(HikeStatus.FULL, hike.status)
        assertTrue(hike.waitlist().isEmpty())
    }

    @Et("""^(?:que )?le randonneur "([^"]+)" a une inscription confirmée$""")
    fun inscriptionConfirmee(name: String) {
        val hike = world.requireHike()
        // La randonnée est déjà complète : le randonneur nommé est l'un des participants confirmés.
        val firstConfirmed = hike.confirmedRegistrations().first()
        world.hikers[name] = world.hikerRepository.find(firstConfirmed.hikerId)!!
    }

    @Et("""^(?:que )?le randonneur "([^"]+)" est en position (\d+) sur la liste d'attente$""")
    fun enListeAttente(name: String, position: Int) {
        val hiker = world.hiker(name)
        world.register(world.requireHike(), hiker)
        assertEquals(position, world.requireHike().waitlistPositionOf(hiker.id))
    }

    @Quand("""^(\S+) annule son inscription$""")
    fun annuleSonInscription(name: String) = cancel(name)

    @Alors("""^l'inscription (?:d'|de )(\S+) passe (?:automatiquement )?au statut "(\w+)"$""")
    fun inscriptionPasseAuStatut(name: String, status: String) {
        world.assertSucceeded()
        val hikerId = world.hikers[name]!!.id
        val registration = world.hikeRepository.find(world.requireHike().id)!!
            .registrations.last { it.hikerId == hikerId }
        assertEquals(RegistrationStatus.valueOf(status), registration.status)
    }

    @Et("""^(\S+) reçoit un courriel notifiant sa confirmation automatique$""")
    fun courrielRepechage(name: String) {
        val mail = world.emailService.sentTo(world.hikers[name]!!.email).single()
        assertTrue(mail.body.contains("confirmée automatiquement"))
    }

    @Et("""^(?:qu')?un randonneur confirmé annule son inscription$""")
    fun unConfirmeAnnule() {
        val registration = world.requireHike().confirmedRegistrations().first()
        world.hikers["Confirmé"] = world.hikerRepository.find(registration.hikerId)!!
        cancel("Confirmé")
        world.assertSucceeded()
    }

    @Et("""^(\d+) place devient disponible pour d'autres membres$""")
    fun placeDisponible(count: Int) =
        assertEquals(count, world.hikeRepository.find(world.requireHike().id)!!.remainingSeats())

    @Étantdonné("""^une randonnée dont la date limite d'inscription est passée$""")
    fun dateLimitePassee() {
        val deadline = world.now().plusDays(1)
        val hike = world.hike("Randonnée échue", SkillLevel.INTERMEDIATE, deadline.plusDays(2), 10, deadline)
        world.register(hike, world.hiker("Retardataire"))
        world.clock.setTo(deadline.plusHours(1))
    }

    @Quand("""^un randonneur tente d'annuler son inscription$""")
    fun tenteAnnuler() = cancel("Retardataire")

    @Alors("""^le système refuse l'annulation car la randonnée est fermée$""")
    fun refusFermee() {
        world.assertRejected("fermée")
        assertEquals(
            RegistrationStatus.CONFIRMED,
            world.requireHike().activeRegistrationOf(world.hikers["Retardataire"]!!.id)!!.status
        )
    }
}
