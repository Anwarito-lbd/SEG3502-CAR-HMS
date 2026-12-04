package seg3102.carhms.domain.member.valueobjects

/**
 * Niveau d'habileté (objet-valeur). Échelle strictement ordonnée :
 * BEGINNER (1) < INTERMEDIATE (2) < ADVANCED (3) < EXPERT (4).
 * Sert aussi à coter la difficulté d'un sentier et le niveau maximal d'un organisateur.
 */
enum class SkillLevel(val levelOrder: Int) {
    BEGINNER(1),
    INTERMEDIATE(2),
    ADVANCED(3),
    EXPERT(4);

    /** Règle D <= L + 1 : un randonneur peut viser son niveau ou un niveau au-dessus. */
    fun canAttempt(difficulty: SkillLevel): Boolean = difficulty.levelOrder <= levelOrder + 1

    /** Vrai si ce niveau est au moins égal au niveau donné. */
    fun covers(difficulty: SkillLevel): Boolean = levelOrder >= difficulty.levelOrder
}
