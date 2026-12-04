package seg3102.carhms.contracts.steps

import io.cucumber.datatable.DataTable
import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import seg3102.carhms.application.dtos.queries.RegisterHikerDto
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.valueobjects.MembershipStatus
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.util.UUID

/** Définitions d'étapes du contrat register_hiker.feature (UC06). */
class RegisterHikerSteps(private val world: ContractWorld) {
    private var invitationCode = ""
    private var invitationEmail = ""

    private fun dto(
        code: String = invitationCode,
        dateOfBirth: LocalDate = LocalDate.of(1998, 5, 14),
        guardian: String? = null
    ) = RegisterHikerDto(
        invitationCode = code, email = invitationEmail, firstName = "Sophie", lastName = "Bernard",
        phone = "613-555-0144", homeAddress = "123 Rue Principale", dateOfBirth = dateOfBirth,
        emergencyContactName = "Paul Bernard", emergencyContactPhone = "613-555-0199",
        skillLevel = SkillLevel.INTERMEDIATE, liabilityWaiverAccepted = true, legalGuardianName = guardian
    )

    private fun registered(): Hiker {
        world.assertSucceeded()
        val hiker = world.hikerRepository.find(world.lastResult as UUID)
        assertNotNull(hiker)
        return hiker!!
    }

    @Étantdonné("""^(?:qu')?un code d'invitation valide "([^"]+)" a été émis pour le courriel "([^"]+)"$""")
    fun codeEmis(code: String, email: String) {
        invitationCode = code
        invitationEmail = email
        world.invitation(code, email)
    }

    @Quand("""^un membre soumet le formulaire d'enregistrement avec :$""")
    fun soumetFormulaire(table: DataTable) {
        val d = table.asMap(String::class.java, String::class.java).mapValues { it.value.trim() }
        val command = RegisterHikerDto(
            invitationCode = d["codeInvitation"]!!, email = d["courriel"]!!, firstName = d["prenom"]!!,
            lastName = d["nom"]!!, phone = d["telephone"]!!, homeAddress = d["adresse"]!!,
            dateOfBirth = LocalDate.parse(d["dateNaissance"]!!), emergencyContactName = d["contactUrgenceNom"]!!,
            emergencyContactPhone = d["contactUrgenceTel"]!!, skillLevel = SkillLevel.valueOf(d["niveauHabileté"]!!),
            liabilityWaiverAccepted = d["dechargeAcceptee"]!!.toBoolean()
        )
        world.attempt { world.registerHiker.registerHiker(command) }
    }

    @Alors("""^le compte randonneur est créé avec un statut d'adhésion "(\w+)"$""")
    fun compteCreeAvecStatut(status: String) =
        assertEquals(MembershipStatus.valueOf(status), registered().membershipStatus)

    @Et("""^le code d'invitation "([^"]+)" devient utilisé et non réutilisable$""")
    fun codeUtilise(code: String) {
        assertTrue(world.invitationCodeRepository.findByCode(code)!!.isUsed)
        world.attempt { world.registerHiker.registerHiker(dto(code)) }
        world.assertRejected("déjà été utilisé")
    }

    @Quand("""^un membre âgé de (\d+) ans soumet son inscription avec la décharge signée par son tuteur légal "([^"]+)"$""")
    fun mineurAvecTuteur(age: Long, guardian: String) {
        val birth = world.now().toLocalDate().minusYears(age)
        world.attempt { world.registerHiker.registerHiker(dto(dateOfBirth = birth, guardian = guardian)) }
    }

    @Quand("""^un membre âgé de (\d+) ans soumet son inscription sans indiquer de tuteur légal$""")
    fun mineurSansTuteur(age: Long) {
        val birth = world.now().toLocalDate().minusYears(age)
        world.attempt { world.registerHiker.registerHiker(dto(dateOfBirth = birth)) }
    }

    @Alors("""^le compte randonneur est créé avec succès$""")
    fun compteCree() {
        registered()
    }

    @Et("""^le nom du tuteur légal "([^"]+)" est consigné dans le dossier$""")
    fun tuteurConsigne(guardian: String) = assertEquals(guardian, registered().legalGuardianName)

    @Quand("""^un utilisateur tente de s'inscrire avec le code "([^"]+)"$""")
    fun tenteAvecCode(code: String) {
        world.attempt { world.registerHiker.registerHiker(dto(code)) }
    }

    @Alors("""^le système rejette l'inscription avec un message d'erreur$""")
    fun rejetteInscription() {
        world.assertRejected()
        assertTrue(world.lastError!!.message!!.isNotBlank())
    }

    @Et("""^aucun compte randonneur n'est créé$""")
    fun aucunCompte() = assertEquals(0, world.hikerRepository.count())
}
