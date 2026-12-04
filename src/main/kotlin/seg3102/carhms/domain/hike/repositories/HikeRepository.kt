package seg3102.carhms.domain.hike.repositories

import seg3102.carhms.domain.hike.entities.Hike
import java.util.UUID

interface HikeRepository {
    fun find(id: UUID): Hike?
    fun findAll(): List<Hike>
    fun save(hike: Hike): Hike
}
