package seg3102.carhms.infrastructure.persistence

import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.domain.hike.entities.Hike
import seg3102.carhms.domain.hike.repositories.HikeRepository
import seg3102.carhms.domain.identity.entities.UserAccount
import seg3102.carhms.domain.identity.repositories.UserAccountRepository
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.entities.InvitationCode
import seg3102.carhms.domain.member.repositories.HikerRepository
import seg3102.carhms.domain.member.repositories.InvitationCodeRepository
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.repositories.TrailRepository
import java.util.UUID

@Repository
@Transactional
class JpaHikeRepository(private val hikes: HikeJpaRepository) : HikeRepository {
    @Transactional(readOnly = true)
    override fun find(id: UUID): Hike? = hikes.findById(id).map { it.toDomain() }.orElse(null)

    @Transactional(readOnly = true)
    override fun findAll(): List<Hike> = hikes.findAll().map { it.toDomain() }

    override fun save(hike: Hike): Hike {
        val entity = hikes.findById(hike.id).orElseGet {
            HikeEntity().apply { id = hike.id }
        }
        entity.syncFrom(hike)
        hikes.save(entity)
        return hike
    }
}

@Repository
@Transactional
class JpaHikerRepository(private val hikers: HikerJpaRepository) : HikerRepository {
    @Transactional(readOnly = true)
    override fun find(id: UUID): Hiker? = hikers.findById(id).map { it.toDomain() }.orElse(null)

    @Transactional(readOnly = true)
    override fun findByEmail(email: String): Hiker? = hikers.findByEmailIgnoreCase(email)?.toDomain()

    @Transactional(readOnly = true)
    override fun findAll(): List<Hiker> = hikers.findAll().map { it.toDomain() }

    override fun save(hiker: Hiker): Hiker {
        val entity = hikers.findById(hiker.id).orElseGet {
            HikerEntity().apply { id = hiker.id }
        }
        entity.syncFrom(hiker)
        hikers.save(entity)
        return hiker
    }
}

@Repository
@Transactional
class JpaInvitationCodeRepository(private val invitations: InvitationJpaRepository) : InvitationCodeRepository {
    @Transactional(readOnly = true)
    override fun findByCode(code: String): InvitationCode? = invitations.findById(code).map { it.toDomain() }.orElse(null)

    override fun save(invitationCode: InvitationCode): InvitationCode {
        val entity = invitations.findById(invitationCode.code).orElseGet {
            InvitationEntity().apply { code = invitationCode.code }
        }
        entity.syncFrom(invitationCode)
        invitations.save(entity)
        return invitationCode
    }
}

@Repository
@Transactional
class JpaTrailRepository(private val trails: TrailJpaRepository) : TrailRepository {
    @Transactional(readOnly = true)
    override fun find(id: String): Trail? = trails.findById(id).map { it.toDomain() }.orElse(null)

    @Transactional(readOnly = true)
    override fun findByName(name: String): List<Trail> = trails.findByNameIgnoreCase(name).map { it.toDomain() }

    @Transactional(readOnly = true)
    override fun findAll(): List<Trail> = trails.findAll().map { it.toDomain() }

    override fun save(trail: Trail): Trail {
        val entity = trails.findById(trail.id).orElseGet {
            TrailEntity().apply { id = trail.id }
        }
        entity.syncFrom(trail)
        trails.save(entity)
        return trail
    }
}

@Repository
@Transactional
class JpaUserAccountRepository(private val accounts: UserAccountJpaRepository) : UserAccountRepository {
    @Transactional(readOnly = true)
    override fun find(id: UUID): UserAccount? = accounts.findById(id).map { it.toDomain() }.orElse(null)

    @Transactional(readOnly = true)
    override fun findByEmail(email: String): UserAccount? = accounts.findByEmailIgnoreCase(email)?.toDomain()

    override fun save(account: UserAccount): UserAccount {
        val entity = accounts.findById(account.id).orElseGet {
            UserAccountEntity().apply { id = account.id }
        }
        entity.syncFrom(account)
        accounts.save(entity)
        return account
    }
}
