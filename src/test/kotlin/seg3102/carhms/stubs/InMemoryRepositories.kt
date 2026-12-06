package seg3102.carhms.stubs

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

/** Stubs des dépôts : stockage en mémoire (les vraies implémentations viendront au livrable 3). */
class InMemoryHikeRepository : HikeRepository {
    private val hikes = linkedMapOf<UUID, Hike>()
    override fun find(id: UUID): Hike? = hikes[id]
    override fun findAll(): List<Hike> = hikes.values.toList()
    override fun save(hike: Hike): Hike { hikes[hike.id] = hike; return hike }
    fun count(): Int = hikes.size
}

class InMemoryHikerRepository : HikerRepository {
    private val hikers = linkedMapOf<UUID, Hiker>()
    override fun find(id: UUID): Hiker? = hikers[id]
    override fun findByEmail(email: String): Hiker? = hikers.values.firstOrNull { it.email.equals(email, true) }
    override fun findAll(): List<Hiker> = hikers.values.toList()
    override fun save(hiker: Hiker): Hiker { hikers[hiker.id] = hiker; return hiker }
    fun count(): Int = hikers.size
}

class InMemoryInvitationCodeRepository : InvitationCodeRepository {
    private val codes = linkedMapOf<String, InvitationCode>()
    override fun findByCode(code: String): InvitationCode? = codes[code]
    override fun save(invitationCode: InvitationCode): InvitationCode {
        codes[invitationCode.code] = invitationCode; return invitationCode
    }
}

class InMemoryTrailRepository : TrailRepository {
    private val trails = linkedMapOf<String, Trail>()
    override fun find(id: String): Trail? = trails[id]
    override fun findByName(name: String): List<Trail> = trails.values.filter { it.name.equals(name, true) }
    override fun findAll(): List<Trail> = trails.values.toList()
    override fun save(trail: Trail): Trail { trails[trail.id] = trail; return trail }
}

class InMemoryUserAccountRepository : UserAccountRepository {
    private val accounts = linkedMapOf<UUID, UserAccount>()
    override fun find(id: UUID): UserAccount? = accounts[id]
    override fun findByEmail(email: String): UserAccount? = accounts.values.firstOrNull { it.email == email }
    override fun save(account: UserAccount): UserAccount { accounts[account.id] = account; return account }
}
