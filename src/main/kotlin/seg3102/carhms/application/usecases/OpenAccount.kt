package seg3102.carhms.application.usecases

import java.util.UUID

/** Ouverture du compte (rôle randonneur) et octroi du rôle organisateur après certification. */
interface OpenAccount {
    fun openHikerAccount(hikerId: UUID, email: String, rawPassword: String)
    fun grantOrganizer(hikerId: UUID)
}
