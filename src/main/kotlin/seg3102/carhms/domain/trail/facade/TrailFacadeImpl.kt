package seg3102.carhms.domain.trail.facade

import seg3102.carhms.domain.common.EntityNotFoundException
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.repositories.TrailRepository

class TrailFacadeImpl(private val trailRepository: TrailRepository) : TrailFacade {
    override fun getTrail(trailId: String): Trail =
        trailRepository.find(trailId) ?: throw EntityNotFoundException("Sentier CCN introuvable : $trailId")

    override fun findTrailIdsByName(name: String): Set<String> =
        trailRepository.findByName(name).map { it.id }.toSet()

    override fun listTrails(): List<Trail> = trailRepository.findAll().sortedBy { it.name }
}
