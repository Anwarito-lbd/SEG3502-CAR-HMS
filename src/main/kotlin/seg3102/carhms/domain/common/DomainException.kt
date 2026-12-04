package seg3102.carhms.domain.common

/**
 * Violation d'une règle métier (invariant d'agrégat, précondition d'un cas d'utilisation).
 * Le message est destiné à être affiché à l'acteur.
 */
class DomainException(message: String) : RuntimeException(message)

/** Ressource demandée introuvable dans un dépôt. */
class EntityNotFoundException(message: String) : RuntimeException(message)
