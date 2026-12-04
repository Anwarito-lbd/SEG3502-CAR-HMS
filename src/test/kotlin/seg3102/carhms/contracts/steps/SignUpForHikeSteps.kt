package seg3102.carhms.contracts.steps

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import seg3102.carhms.application.dtos.queries.SignUpForHikeDto
import seg3102.carhms.application.dtos.queries.SignUpResultDto
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.member.valueobjects.MembershipStatus
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDateTime

/** Définitions d'étapes du contrat sign_up_for_hike.feature (UC03). */
class SignUpForHikeSteps(private val world: ContractWorld) {
    private val result: SignUpResultDto get() {
        world.assertSucceeded()
        return world.lastResult as SignUpResultDto
    }

    @Étantdonné("""^un randonneur "([^"]+)" avec une adhésion "(\w+)" et un niveau "(\w+)"$""")
    fun randonneurAvecAdhesion(name: String, status: String, level: String) {
        world.hiker(name, SkillLevel.valueOf(level), MembershipStatus.valueOf(status))
    }

    @Étantdonné("""^un randonneur débutant "([^"]+)" de niveau "(\w+)"$""")
    fun randonneurDebutant(name: String, level: String) {
        world.hiker(name, SkillLevel.valueOf(level))
    }

    @Et("""^une randonnée (?:ouverte|difficile) "([^"]+)" de niveau "(\w+)"(?: avec une capacité maximale de (\d+))?$""")
    fun randonneeDeNiveau(title: String, level: String, capacity: Int?) {
        world.hike(title, SkillLevel.valueOf(level), LocalDateTime.of(2026, 10, 30, 9, 0), capacity ?: 10)
    }

    @Étantdonné("""^(?:que )?la randonnée compte actuellement (\d+) inscriptions confirmées$""")
    fun compteInscriptions(count: Int) {
        world.registerParticipants(world.requireHike(), count)
        assertEquals(count, world.requireHike().confirmedRegistrations().size)
    }

    @Étantdonné("""^(?:que )?la randonnée a le statut "FULL" avec (\d+) participants$""")
    fun randonneeComplete(count: Int) {
        world.registerParticipants(world.requireHike(), count)
        assertEquals(HikeStatus.FULL, world.requireHike().status)
    }

    @Quand("""^(\S+) (?:confirme son inscription|tente de s'inscrire) à "([^"]+)"$""")
    fun inscription(name: String, title: String) {
        val dto = SignUpForHikeDto(world.hikers[name]!!.id, world.hikes[title]!!.id)
        world.attempt { world.signUpForHike.signUpForHike(dto) }
    }

    @Alors("""^son inscription a le statut "(\w+)"$""")
    fun statutInscription(status: String) = assertEquals(RegistrationStatus.valueOf(status), result.status)

    @Et("""^la randonnée compte désormais (\d+) participants$""")
    fun compteDesormais(count: Int) =
        assertEquals(count, world.hikeRepository.find(world.requireHike().id)!!.confirmedRegistrations().size)

    @Et("""^un courriel de confirmation est envoyé à (\S+)$""")
    fun courrielConfirmation(name: String) {
        val mails = world.emailService.sentTo(world.hikers[name]!!.email)
        assertEquals(1, mails.size)
        assertTrue(mails.single().subject.contains("confirmée"))
    }

    @Et("""^sa position dans la liste d'attente est (\d+)$""")
    fun positionAttente(position: Int) = assertEquals(position, result.waitlistPosition)

    @Et("""^(\S+) reçoit un courriel lui indiquant sa position d'attente$""")
    fun courrielPosition(name: String) {
        val mail = world.emailService.sentTo(world.hikers[name]!!.email).single()
        assertTrue(mail.body.contains("position ${result.waitlistPosition}"))
    }

    @Alors("""^le système refuse l'inscription car la difficulté dépasse son niveau autorisé$""")
    fun refusDifficulte() {
        world.assertRejected("dépasse le niveau autorisé")
        assertTrue(world.requireHike().registrations.isEmpty())
    }
}
