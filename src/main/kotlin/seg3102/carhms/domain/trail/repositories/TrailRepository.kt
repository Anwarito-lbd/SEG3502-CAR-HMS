package seg3102.carhms.domain.trail.repositories

import seg3102.carhms.domain.trail.entities.Trail

/** Dépôt du cache local des sentiers CCN. */
interface TrailRepository {
    fun find(id: String): Trail?
    fun findByName(name: String): List<Trail>
    fun findAll(): List<Trail>
    fun save(trail: Trail): Trail
}
