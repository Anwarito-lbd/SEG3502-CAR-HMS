package seg3102.carhms.infrastructure.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface HikeJpaRepository : JpaRepository<HikeEntity, UUID>

interface HikerJpaRepository : JpaRepository<HikerEntity, UUID> {
    fun findByEmailIgnoreCase(email: String): HikerEntity?
}

interface InvitationJpaRepository : JpaRepository<InvitationEntity, String>

interface TrailJpaRepository : JpaRepository<TrailEntity, String> {
    fun findByNameIgnoreCase(name: String): List<TrailEntity>
}

interface UserAccountJpaRepository : JpaRepository<UserAccountEntity, UUID> {
    fun findByEmailIgnoreCase(email: String): UserAccountEntity?
}
