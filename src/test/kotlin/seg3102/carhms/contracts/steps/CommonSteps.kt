package seg3102.carhms.contracts.steps

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Étantdonné
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import java.time.LocalDate
import java.time.LocalTime

/** Étapes communes à plusieurs contrats (horloge, statut de randonnée, événements de domaine). */
class CommonSteps(private val world: ContractWorld) {

    @Étantdonné("""^(?:que )?la date actuelle est "([^"]+)"(?: \(J-1\))?$""")
    fun laDateActuelleEst(date: String) {
        world.clock.setTo(LocalDate.parse(date).atTime(LocalTime.of(9, 0)))
    }

    @Alors("""^(?:le statut de la randonnée (?:bascule (?:automatiquement )?à|devient|redevient)|la randonnée conserve son statut) "(\w+)"$""")
    fun leStatutDeLaRandonnee(status: String) {
        assertNull(world.lastError, "Erreur inattendue : ${world.lastError?.message}")
        val hike = world.hikeRepository.find(world.requireHike().id)!!
        assertEquals(HikeStatus.valueOf(status), hike.status)
    }

    @Alors("""^l'événement de domaine "(\w+)" est émis$""")
    fun evenementEmis(eventName: String) {
        assertTrue(
            world.events.events.any { it::class.simpleName == eventName },
            "Événement $eventName non émis ; émis : ${world.events.events.map { it::class.simpleName }}"
        )
    }
}

/** Vérifie qu'une règle métier a été violée (exception levée par le domaine). */
fun ContractWorld.assertRejected(messagePart: String? = null) {
    val error = lastError
    assertNotNull(error, "Le système aurait dû refuser l'opération")
    if (messagePart != null) {
        assertTrue(
            error!!.message!!.contains(messagePart, ignoreCase = true),
            "Message inattendu : ${error.message} (attendu : $messagePart)"
        )
    }
}

fun ContractWorld.assertSucceeded() {
    assertNull(lastError, "Erreur inattendue : ${lastError?.message}")
}
