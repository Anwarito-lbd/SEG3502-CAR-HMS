package seg3102.carhms.contracts.steps

import io.cucumber.datatable.DataTable
import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import seg3102.carhms.application.dtos.queries.CreateHikeDto
import seg3102.carhms.application.dtos.queries.SignUpForHikeDto
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.hike.valueobjects.RegistrationStatus
import seg3102.carhms.domain.member.entities.LeaderCertification
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

/** Définitions d'étapes du contrat create_hike.feature (UC01). */
class CreateHikeSteps(private val world: ContractWorld) {
    private var createdHikeId: UUID? = null
    private var expectedLatitude: Double? = null
    private var expectedLongitude: Double? = null
    private val defaultTrail = "Sentier des Loups"

    private fun certify(name: String, expiry: LocalDate, level: SkillLevel) {
        val hiker = world.hiker(name, level)
        hiker.assignCertification(
            LeaderCertification("CERT-$name", LocalDate.of(2026, 1, 1), expiry, level, world.administrator())
        )
        world.hikerRepository.save(hiker)
    }

    private fun create(name: String, trailName: String, start: LocalDateTime, deadline: LocalDateTime) {
        val dto = CreateHikeDto(
            organizerId = world.hikers[name]!!.id,
            trailId = world.trails[trailName]!!.id,
            title = "Randonnée de $name",
            description = "Sortie du club",
            startDateTime = start,
            plannedDurationMinutes = 180,
            registrationDeadline = deadline,
            capacity = 15
        )
        world.attempt { world.createHike.createHike(dto) }
    }

    @Étantdonné("""^un organisateur "([^"]+)" avec une certification valide jusqu'au "([^"]+)" de niveau "(\w+)"$""")
    fun organisateurCertifie(name: String, expiry: String, level: String) =
        certify(name, LocalDate.parse(expiry), SkillLevel.valueOf(level))

    @Et("""^un sentier réel de la CCN "([^"]+)" de difficulté "(\w+)" ouvert toute l'année$""")
    fun sentierCcn(name: String, difficulty: String) {
        world.trail(name, SkillLevel.valueOf(difficulty))
    }

    @Quand("""^(\S+) soumet la création de randonnée avec :$""")
    fun soumetCreation(name: String, table: DataTable) {
        val data = table.asMap(String::class.java, String::class.java)
        val dto = CreateHikeDto(
            organizerId = world.hikers[name]!!.id,
            trailId = world.trails[data["sentier"]!!.trim()]!!.id,
            title = data["titre"]!!.trim(),
            description = "Randonnée d'automne",
            startDateTime = LocalDateTime.parse(data["dateHeureDebut"]!!.trim()),
            plannedDurationMinutes = data["dureePrevueMinutes"]!!.trim().toInt(),
            registrationDeadline = LocalDateTime.parse(data["dateLimiteInscription"]!!.trim()),
            capacity = data["capacite"]!!.trim().toInt(),
            meetingPointLatitude = data["latitudePointRencontre"]?.trim()?.toDouble(),
            meetingPointLongitude = data["longitudePointRencontre"]?.trim()?.toDouble()
        )
        expectedLatitude = dto.meetingPointLatitude
        expectedLongitude = dto.meetingPointLongitude
        world.attempt { world.createHike.createHike(dto) }
        createdHikeId = world.lastResult as UUID?
    }

    @Alors("""^la randonnée est enregistrée avec succès avec le statut "(\w+)"$""")
    fun enregistreeAvecStatut(status: String) {
        world.assertSucceeded()
        val hike = world.hikeRepository.find(createdHikeId!!)
        assertNotNull(hike)
        assertEquals(HikeStatus.valueOf(status), hike!!.status)
        world.currentHike = hike
    }

    @Et("""^un identifiant unique lui est attribué$""")
    fun identifiantUnique() {
        assertNotNull(createdHikeId)
        assertEquals(1, world.hikeRepository.findAll().count { it.id == createdHikeId })
    }

    @Et("""^le point de rencontre indiqué est enregistré sur la randonnée$""")
    fun pointDeRencontreEnregistre() {
        val hike = world.hikeRepository.find(createdHikeId!!)
        assertNotNull(hike)
        val point = hike!!.meetingPoint
        if (expectedLatitude == null && expectedLongitude == null) {
            assertNull(point)
        } else {
            assertNotNull(point)
            assertEquals(expectedLatitude, point!!.latitude)
            assertEquals(expectedLongitude, point.longitude)
        }
    }

    @Et("""^les membres peuvent désormais s'y inscrire$""")
    fun membresPeuventSInscrire() {
        val member = world.hiker("Membre", SkillLevel.INTERMEDIATE)
        val result = world.signUpForHike.signUpForHike(SignUpForHikeDto(member.id, createdHikeId!!))
        assertEquals(RegistrationStatus.CONFIRMED, result.status)
    }

    @Quand("""^(\S+) tente de fixer la date limite à "([^"]+)" pour une randonnée le "([^"]+)" \((\d+) jours d'écart\)$""")
    fun tenteDateLimite(name: String, deadline: String, start: String, @Suppress("UNUSED_PARAMETER") gap: Int) {
        create(
            name, defaultTrail,
            LocalDate.parse(start).atTime(LocalTime.of(9, 30)),
            LocalDate.parse(deadline).atTime(LocalTime.of(18, 0))
        )
    }

    @Alors("""^le système refuse la création car la date limite précède la randonnée de plus de 2 semaines$""")
    fun refusDateLimite() = world.assertRejected("plus de 2 semaines")

    @Et("""^aucune randonnée n'est enregistrée$""")
    fun aucuneRandonnee() = assertEquals(0, world.hikeRepository.count())

    @Étantdonné("""^(?:que )?la certification d'(\S+) expire le "([^"]+)"$""")
    fun certificationExpire(name: String, expiry: String) {
        val current = world.hikers[name]!!.certification!!
        certify(name, LocalDate.parse(expiry), current.maxOrganizerLevel)
    }

    @Quand("""^(\S+) tente de créer une randonnée pour le "([^"]+)"$""")
    fun tenteCreerPourDate(name: String, start: String) {
        val startDate = LocalDate.parse(start)
        create(name, defaultTrail, startDate.atTime(LocalTime.of(9, 30)), startDate.minusDays(5).atTime(18, 0))
    }

    @Alors("""^le système rejette la création car sa certification sera expirée$""")
    fun rejetCertificationExpiree() = world.assertRejected("certification de l'organisateur sera expirée")

    @Étantdonné("""^un sentier très difficile "([^"]+)" de niveau "(\w+)"$""")
    fun sentierTresDifficile(name: String, level: String) {
        world.trail(name, SkillLevel.valueOf(level))
    }

    @Quand("""^(\S+) \(niveau organisateur (\w+)\) tente de créer une randonnée sur "([^"]+)"$""")
    fun tenteCreerSurSentier(name: String, level: String, trailName: String) {
        assertEquals(SkillLevel.valueOf(level), world.hikers[name]!!.certification!!.maxOrganizerLevel)
        create(name, trailName, LocalDateTime.of(2026, 10, 30, 9, 30), LocalDateTime.of(2026, 10, 25, 18, 0))
    }

    @Alors("""^le système rejette la création car la difficulté du sentier dépasse son niveau certifié$""")
    fun rejetDifficulte() = world.assertRejected("dépasse le niveau certifié")
}
