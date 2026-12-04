package seg3102.carhms.contracts.steps

import io.cucumber.datatable.DataTable
import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Mais
import io.cucumber.java.fr.Quand
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import seg3102.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3102.carhms.application.dtos.queries.HikeSummaryDto
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import java.time.LocalDate
import java.time.LocalTime

/** Définitions d'étapes du contrat browse_hikes.feature (UC05). */
class BrowseHikesSteps(private val world: ContractWorld) {
    private val expectedSeats = mutableMapOf<String, Int>()
    private var results: List<HikeSummaryDto> = emptyList()

    @Et("""^(?:que )?les randonnées suivantes sont enregistrées dans le système :$""")
    fun randonneesEnregistrees(table: DataTable) {
        val capacity = 12
        table.asMaps().forEach { row ->
            val start = LocalDate.parse(row["date"]!!.trim()).atTime(LocalTime.of(9, 0))
            val hike = world.hike(
                title = row["titre"]!!.trim(),
                difficulty = SkillLevel.valueOf(row["difficulte"]!!.trim()),
                start = start,
                capacity = capacity,
                trailName = row["sentier"]!!.trim()
            )
            val seats = row["places"]!!.trim().toInt()
            world.registerParticipants(hike, capacity - seats)
            assertEquals(HikeStatus.valueOf(row["statut"]!!.trim()), hike.status)
            expectedSeats[hike.title] = seats
        }
    }

    @Quand("""^un visiteur consulte la liste des randonnées ouvertes aux inscriptions$""")
    fun visiteurConsulte() {
        results = world.browseHikes.browseHikes(BrowseHikesQueryDto())
    }

    @Alors("""^le système affiche (\d+) randonnées triées par date chronologique$""")
    fun afficheTriees(count: Int) {
        assertEquals(count, results.size)
        assertEquals(results.sortedBy { it.startDateTime }, results)
    }

    @Et("""^chaque entrée indique le sentier, l'organisateur, la difficulté et les places restantes$""")
    fun chaqueEntree() {
        results.forEach {
            assertTrue(it.trailName.isNotBlank())
            assertTrue(it.organizerName.isNotBlank())
            assertEquals(world.hikes[it.title]!!.difficulty, it.difficulty)
            assertEquals(expectedSeats[it.title], it.remainingSeats)
        }
    }

    @Quand("""^un utilisateur recherche des randonnées sur le sentier "([^"]+)"$""")
    fun rechercheParSentier(trailName: String) {
        results = world.browseHikes.browseHikes(BrowseHikesQueryDto(trailName = trailName))
    }

    @Alors("""^le système retourne uniquement la randonnée "([^"]+)"$""")
    fun retourneUniquement(title: String) {
        assertEquals(listOf(title), results.map { it.title })
    }

    @Étantdonné("""^(?:qu')?un randonneur connecté a un niveau d'habileté "(\w+)"$""")
    fun randonneurConnecteNiveau(level: String) {
        world.currentHiker = world.hiker("Visiteur", SkillLevel.valueOf(level))
    }

    @Quand("""^il consulte les randonnées adaptées à son profil$""")
    fun consulteAdaptees() {
        results = world.browseHikes.browseHikes(BrowseHikesQueryDto(connectedHikerId = world.currentHiker!!.id))
    }

    @Alors("""^le système affiche les randonnées de difficulté "(\w+)" et "(\w+)"$""")
    fun afficheDifficultes(first: String, second: String) {
        val levels = setOf(SkillLevel.valueOf(first), SkillLevel.valueOf(second))
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.difficulty in levels })
        assertEquals(levels, results.map { it.difficulty }.toSet())
    }

    @Mais("""^le système n'inclut pas la randonnée "([^"]+)" de niveau "(\w+)"$""")
    fun nInclutPas(title: String, level: String) {
        assertFalse(results.any { it.title == title })
        assertEquals(SkillLevel.valueOf(level), world.hikes[title]!!.difficulty)
    }
}
