package seg3102.carhms.domain.identity.facade

import java.util.UUID

/** Façade du sous-domaine Authentification & Sécurité (contrôle des rôles). */
interface IdentityFacade {
    fun isAdministrator(userId: UUID): Boolean
}
