package seg3102.carhms.domain.member.facade

import seg3102.carhms.application.dtos.queries.RegisterCertificationDto
import seg3102.carhms.application.dtos.queries.RegisterHikerDto
import seg3102.carhms.application.dtos.queries.UpdateHikerProfileDto
import seg3102.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3102.carhms.domain.member.entities.Hiker
import java.util.UUID

/** Façade du sous-domaine Membres & Certifications. */
interface MemberFacade {
    fun registerHiker(hikerInfo: RegisterHikerDto): UUID
    fun updateHikerProfile(profileInfo: UpdateHikerProfileDto): Boolean
    fun updateMembershipStatus(statusInfo: UpdateMembershipStatusDto): Boolean
    fun registerLeaderCertification(certificationInfo: RegisterCertificationDto): Boolean
    fun getHiker(hikerId: UUID): Hiker
    fun listHikers(): List<Hiker>
}
