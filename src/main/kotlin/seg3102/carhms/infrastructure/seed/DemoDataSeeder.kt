package seg3102.carhms.infrastructure.seed

import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate
import seg3102.carhms.application.dtos.queries.CreateHikeDto
import seg3102.carhms.application.services.PasswordHasher
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.hike.factories.HikeFactory
import seg3102.carhms.domain.hike.valueobjects.HikeSchedule
import seg3102.carhms.domain.hike.valueobjects.HikeStatus
import seg3102.carhms.domain.hike.valueobjects.MeetingPoint
import seg3102.carhms.domain.hike.repositories.HikeRepository
import seg3102.carhms.domain.identity.facade.IdentityFacade
import seg3102.carhms.domain.identity.valueobjects.Role
import seg3102.carhms.domain.member.entities.InvitationCode
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.member.factories.HikerFactory
import seg3102.carhms.domain.member.repositories.HikerRepository
import seg3102.carhms.domain.member.repositories.InvitationCodeRepository
import seg3102.carhms.domain.member.valueobjects.EmergencyContact
import seg3102.carhms.domain.member.valueobjects.PersonalInfo
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import seg3102.carhms.domain.trail.factories.TrailFactory
import seg3102.carhms.domain.trail.repositories.TrailRepository
import seg3102.carhms.domain.trail.valueobjects.TrailSector
import seg3102.carhms.domain.trail.valueobjects.TrailType
import seg3102.carhms.infrastructure.external.NccTrailDataset
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Component
@Order(0)
class DemoDataSeeder(
    private val dataset: NccTrailDataset,
    private val trailFactory: TrailFactory,
    private val trailRepository: TrailRepository,
    private val hikerFactory: HikerFactory,
    private val hikerRepository: HikerRepository,
    private val memberFacade: MemberFacade,
    private val identityFacade: IdentityFacade,
    private val passwordHasher: PasswordHasher,
    private val invitationCodeRepository: InvitationCodeRepository,
    private val hikeFacade: HikeFacade,
    private val hikeFactory: HikeFactory,
    private val hikeRepository: HikeRepository,
    private val clock: Clock,
    private val transactions: TransactionTemplate
) : ApplicationRunner {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        transactions.executeWithoutResult { seed() }
    }

    private fun seed() {
        dataset.trails.forEach { trail ->
            if (trailRepository.find(trail.id) == null) {
                trailRepository.save(
                    trailFactory.createTrail(
                        trail.id, trail.name, TrailType.TRAIL, trail.surface, trail.difficulty, trail.season,
                        TrailSector.GATINEAU_PARK, trail.hasParking, trail.start, true
                    )
                )
            }
        }
        if (identityFacade.findAccountByEmail(ADMIN_EMAIL) == null) {
            identityFacade.openAccount(
                UUID.randomUUID(), ADMIN_EMAIL, passwordHasher.hash(ADMIN_PASSWORD), setOf(Role.ADMINISTRATOR)
            )
        }
        val eric = ensureHiker(
            email = ERIC_EMAIL,
            password = ERIC_PASSWORD,
            firstName = "Éric",
            lastName = "Lavoie",
            phone = "819-555-0142",
            address = "18 chemin de la Rivière, Chelsea",
            birth = LocalDate.of(1988, 5, 16),
            emergencyName = "Camille Lavoie",
            emergencyPhone = "819-555-0190",
            skill = SkillLevel.ADVANCED,
            certificate = "CERT-ERIC-2026"
        )
        val lea = ensureHiker(
            email = LEA_EMAIL,
            password = LEA_PASSWORD,
            firstName = "Léa",
            lastName = "Morel",
            phone = "613-555-0174",
            address = "42 rue de l'Église, Gatineau",
            birth = LocalDate.of(1996, 11, 3),
            emergencyName = "Marc Morel",
            emergencyPhone = "613-555-0118",
            skill = SkillLevel.INTERMEDIATE,
            certificate = null
        )
        listOf(
            "CAIRN-NOVA-2026" to "nova@cairn.club",
            "CAIRN-SAM-2026" to "sam@cairn.club",
            "CAIRN-MINEUR-2026" to "mineur@cairn.club"
        ).forEach { (code, email) ->
            if (invitationCodeRepository.findByCode(code) == null) {
                invitationCodeRepository.save(InvitationCode(code, email, LocalDateTime.now(clock)))
            }
        }
        if (hikeRepository.findAll().isEmpty()) {
            seedHikes(eric, lea)
        }
        log.info("Données de démonstration prêtes ({} sentiers CCN)", dataset.trails.size)
    }

    private fun ensureHiker(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        phone: String,
        address: String,
        birth: LocalDate,
        emergencyName: String,
        emergencyPhone: String,
        skill: SkillLevel,
        certificate: String?
    ): UUID {
        val existing = hikerRepository.findByEmail(email)
        if (existing != null) return existing.id
        val hiker = hikerFactory.createHiker(
            email,
            PersonalInfo(firstName, lastName, phone, address),
            birth,
            EmergencyContact(emergencyName, emergencyPhone),
            skill,
            true,
            null
        )
        if (certificate != null) {
            val adminId = identityFacade.findAccountByEmail(ADMIN_EMAIL)?.id ?: UUID.randomUUID()
            hiker.assignCertification(
                hikerFactory.createLeaderCertification(
                    certificate, LocalDate.of(2026, 1, 15), LocalDate.of(2030, 12, 31), skill, adminId
                )
            )
        }
        hikerRepository.save(hiker)
        val roles = if (certificate != null) setOf(Role.HIKER, Role.ORGANIZER) else setOf(Role.HIKER)
        identityFacade.openAccount(hiker.id, email, passwordHasher.hash(password), roles)
        return hiker.id
    }

    private fun seedHikes(eric: UUID, lea: UUID) {
        val today = LocalDateTime.now(clock).toLocalDate()
        val wolves = dataset.trails.first { it.id == "ncc-des-loups" }
        val champlain = dataset.trails.first { it.id == "ncc-belvedere-champlain" }
        val lauriault = dataset.trails.first { it.id == "ncc-lauriault" }
        val leamy = dataset.trails.first { it.id == "ncc-ruisseau-leamy" }
        val ericHiker = memberFacade.getHiker(eric)
        val leaHiker = memberFacade.getHiker(lea)

        val openId = hikeFacade.createHike(
            CreateHikeDto(
                organizerId = eric,
                trailId = wolves.id,
                title = "Couleurs d'automne sur le sentier des Loups",
                description = "Sortie club sur le sentier 62. Prévoir des bâtons et une gourde.",
                startDateTime = today.plusDays(14).atTime(9, 30),
                plannedDurationMinutes = 180,
                registrationDeadline = today.plusDays(7).atTime(18, 0),
                capacity = 10,
                meetingPointLatitude = wolves.start.latitude + 0.004,
                meetingPointLongitude = wolves.start.longitude + 0.004
            ),
            trailRepository.find(wolves.id)!!,
            ericHiker
        )
        hikeFacade.createHike(
            CreateHikeDto(
                organizerId = eric,
                trailId = leamy.id,
                title = "Ruisseau Leamy en famille",
                description = "Boucle facile, accessible aux débutants.",
                startDateTime = today.plusDays(4).atTime(13, 0),
                plannedDurationMinutes = 90,
                registrationDeadline = today.plusDays(2).atTime(18, 0),
                capacity = 15,
                meetingPointLatitude = leamy.start.latitude,
                meetingPointLongitude = leamy.start.longitude
            ),
            trailRepository.find(leamy.id)!!,
            ericHiker
        )
        val reminderId = hikeFacade.createHike(
            CreateHikeDto(
                organizerId = eric,
                trailId = champlain.id,
                title = "Rappel : belvédère Champlain",
                description = "Départ demain matin. Le rappel J-1 peut être déclenché à la main.",
                startDateTime = today.plusDays(1).atTime(9, 30),
                plannedDurationMinutes = 75,
                registrationDeadline = today.plusDays(1).atTime(6, 0),
                capacity = 12,
                meetingPointLatitude = champlain.start.latitude,
                meetingPointLongitude = champlain.start.longitude
            ),
            trailRepository.find(champlain.id)!!,
            ericHiker
        )
        hikeFacade.signUpHiker(reminderId, leaHiker)
        seedClosingHike(eric, lea, lauriault.start.latitude, lauriault.start.longitude, lauriault.id, lauriault.difficulty, today)
        log.info("Randonnées de démonstration créées, dont {}", openId)
    }

    /**
     * La date limite est déjà échue, donc l'agrégat refuserait une inscription normale.
     * Les inscriptions sont reconstituées pour que la démo puisse fermer la sortie tout de suite.
     */
    private fun seedClosingHike(
        eric: UUID,
        lea: UUID,
        latitude: Double,
        longitude: Double,
        trailId: String,
        difficulty: SkillLevel,
        today: LocalDate
    ) {
        val now = LocalDateTime.now(clock)
        val hike = hikeFactory.createHike(
            organizerId = eric,
            trailId = trailId,
            difficulty = difficulty,
            title = "Clôture : Lauriault au complet",
            description = "La date limite est déjà passée : la fermeture manuelle expire la liste d'attente.",
            schedule = HikeSchedule(today.plusDays(8).atTime(10, 0), 120, today.minusDays(1).atTime(18, 0)),
            capacity = 1,
            createdAt = now.minusDays(3),
            meetingPoint = MeetingPoint(latitude, longitude)
        )
        val confirmed = hikeFactory.createRegistration(lea, now.minusDays(2))
        confirmed.confirm()
        val waiting = hikeFactory.createRegistration(eric, now.minusDays(2).plusMinutes(5))
        waiting.placeOnWaitlist()
        hike.restore(HikeStatus.FULL, listOf(confirmed, waiting), null, null, null, null)
        hikeRepository.save(hike)
    }

    companion object {
        const val ADMIN_EMAIL = "admin@cairn.club"
        const val ADMIN_PASSWORD = "CairnAdmin#12"
        const val ERIC_EMAIL = "eric@cairn.club"
        const val ERIC_PASSWORD = "Organisateur#12"
        const val LEA_EMAIL = "lea@cairn.club"
        const val LEA_PASSWORD = "Randonneur#12"
    }
}
