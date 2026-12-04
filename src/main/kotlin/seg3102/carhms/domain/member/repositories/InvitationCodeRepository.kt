package seg3102.carhms.domain.member.repositories

import seg3102.carhms.domain.member.entities.InvitationCode

interface InvitationCodeRepository {
    fun findByCode(code: String): InvitationCode?
    fun save(invitationCode: InvitationCode): InvitationCode
}
