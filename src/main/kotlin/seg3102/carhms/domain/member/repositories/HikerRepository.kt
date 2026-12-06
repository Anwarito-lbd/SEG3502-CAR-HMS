package seg3102.carhms.domain.member.repositories

import seg3102.carhms.domain.member.entities.Hiker
import java.util.UUID

interface HikerRepository {
    fun find(id: UUID): Hiker?
    fun findByEmail(email: String): Hiker?
    fun findAll(): List<Hiker>
    fun save(hiker: Hiker): Hiker
}
