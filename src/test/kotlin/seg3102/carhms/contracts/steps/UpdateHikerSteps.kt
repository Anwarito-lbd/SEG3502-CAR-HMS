package seg3102.carhms.contracts.steps

import io.cucumber.datatable.DataTable
import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import seg3102.carhms.application.dtos.queries.RegisterCertificationDto
import seg3102.carhms.application.dtos.queries.SignUpForHikeDto
import seg3102.carhms.application.dtos.queries.UpdateHikerProfileDto
import seg3102.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3102.carhms.domain.member.valueobjects.MembershipStatus
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.time.LocalDateTime

/** Définitions d'étapes du contrat update_hiker.feature (UC07). */
class UpdateHikerSteps(private val world: ContractWorld) {
    private val newContactName = "Nathalie Tremblay"
    private val newContactPhone = "613-555-7777"
    private var newPhone = ""

    @Étantdonné("""^un randonneur connecté "(\S+) (\S+)"$""")
    fun randonneurConnecte(first: String, last: String) {
        world.currentHiker = world.hiker(first, lastName = last)
    }

    @Quand("""^(\S+) met à jour son numéro de téléphone vers "([^"]+)" et son contact d'urgence$""")
    fun metAJour(name: String, phone: String) {
        val h = world.hikers[name]!!
        newPhone = phone
        val dto = UpdateHikerProfileDto(
            h.id, h.personalInfo.firstName, h.personalInfo.lastName, phone, h.personalInfo.homeAddress,
            newContactName, newContactPhone, h.skillLevel
        )
        world.attempt { world.updateHiker.updateHikerProfile(dto) }
    }

    @Alors("""^les nouvelles informations sont enregistrées dans son profil$""")
    fun informationsEnregistrees() {
        world.assertSucceeded()
        val stored = world.hikerRepository.find(world.currentHiker!!.id)!!
        assertEquals(newPhone, stored.personalInfo.phone)
        assertEquals(newContactName, stored.emergencyContact.name)
        assertEquals(newContactPhone, stored.emergencyContact.phone)
    }

    @Étantdonné("""^un administrateur connecté$""")
    fun administrateurConnecte() {
        world.administrator()
    }

    @Et("""^un randonneur "([^"]+)"$""")
    fun unRandonneur(name: String) {
        world.currentHiker = world.hiker(name)
    }

    @Quand("""^l'administrateur enregistre la certification suivante pour (\S+) :$""")
    fun enregistreCertification(name: String, table: DataTable) {
        val d = table.asMap(String::class.java, String::class.java).mapValues { it.value.trim() }
        val dto = RegisterCertificationDto(
            hikerId = world.hikers[name]!!.id,
            certificateNumber = d["numeroCertificat"]!!,
            issueDate = LocalDate.parse(d["dateDelivrance"]!!),
            expirationDate = LocalDate.parse(d["dateExpiration"]!!),
            maxOrganizerLevel = SkillLevel.valueOf(d["niveauOrganisateur"]!!),
            approvedBy = world.administrator()
        )
        world.attempt { world.updateHiker.registerLeaderCertification(dto) }
    }

    @Alors("""^(\S+) devient reconnue? comme organisatrice? de randonnée$""")
    fun devientOrganisatrice(name: String) {
        world.assertSucceeded()
        assertTrue(world.hikerRepository.find(world.hikers[name]!!.id)!!.isLeaderOn(world.now().toLocalDate()))
    }

    @Et("""^(\S+) est habilitée? à organiser des randonnées de difficulté jusqu'à "(\w+)"$""")
    fun habilitee(name: String, level: String) {
        val certification = world.hikerRepository.find(world.hikers[name]!!.id)!!.certification!!
        val max = SkillLevel.valueOf(level)
        assertTrue(certification.allowsDifficulty(max))
        SkillLevel.entries.filter { it.levelOrder > max.levelOrder }
            .forEach { assertFalse(certification.allowsDifficulty(it)) }
    }

    @Et("""^un randonneur avec une adhésion "(\w+)"$""")
    fun randonneurAvecAdhesion(status: String) {
        world.currentHiker = world.hiker("Adhérent", status = MembershipStatus.valueOf(status))
    }

    @Quand("""^l'administrateur modifie le statut d'adhésion vers "(\w+)"$""")
    fun modifieStatut(status: String) {
        val dto = UpdateMembershipStatusDto(world.currentHiker!!.id, MembershipStatus.valueOf(status), world.administrator())
        world.attempt { world.updateHiker.updateMembershipStatus(dto) }
    }

    @Alors("""^le statut du randonneur devient "(\w+)"$""")
    fun statutRandonneur(status: String) {
        world.assertSucceeded()
        assertEquals(MembershipStatus.valueOf(status), world.hikerRepository.find(world.currentHiker!!.id)!!.membershipStatus)
    }

    @Et("""^ce randonneur ne peut plus s'inscrire à de nouvelles randonnées$""")
    fun nePeutPlusSInscrire() {
        val hike = world.hike("Balade facile", SkillLevel.BEGINNER, LocalDateTime.of(2026, 10, 30, 9, 0), 10)
        world.attempt { world.signUpForHike.signUpForHike(SignUpForHikeDto(world.currentHiker!!.id, hike.id)) }
        world.assertRejected("adhésion du randonneur n'est pas active")
    }
}
