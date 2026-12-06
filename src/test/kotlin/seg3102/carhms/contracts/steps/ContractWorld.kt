package seg3102.carhms.contracts.steps

import seg3102.carhms.application.usecases.implementation.BrowseHikesImpl
import seg3102.carhms.application.usecases.implementation.CancelHikeImpl
import seg3102.carhms.application.usecases.implementation.CancelSignUpImpl
import seg3102.carhms.application.usecases.implementation.CloseHikeImpl
import seg3102.carhms.application.usecases.implementation.CreateHikeImpl
import seg3102.carhms.application.usecases.implementation.RegisterHikerImpl
import seg3102.carhms.application.usecases.implementation.SendHikeReminderImpl
import seg3102.carhms.application.usecases.implementation.SignUpForHikeImpl
import seg3102.carhms.application.usecases.implementation.UpdateHikerImpl
import seg3102.carhms.domain.hike.entities.Hike
import seg3102.carhms.domain.hike.facade.HikeFacadeImpl
import seg3102.carhms.domain.hike.factories.HikeFactory
import seg3102.carhms.domain.hike.valueobjects.HikeSchedule
import seg3102.carhms.domain.identity.facade.IdentityFacadeImpl
import seg3102.carhms.domain.identity.valueobjects.PasswordHash
import seg3102.carhms.domain.identity.valueobjects.Role
import seg3102.carhms.domain.member.entities.Hiker
import seg3102.carhms.domain.member.entities.InvitationCode
import seg3102.carhms.domain.member.facade.MemberFacadeImpl
import seg3102.carhms.domain.member.valueobjects.EmergencyContact
import seg3102.carhms.domain.member.valueobjects.MembershipStatus
import seg3102.carhms.domain.member.valueobjects.PersonalInfo
import seg3102.carhms.domain.member.valueobjects.SkillLevel
import seg3102.carhms.domain.notification.facade.NotificationFacadeImpl
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.facade.TrailFacadeImpl
import seg3102.carhms.domain.trail.valueobjects.GeoPoint
import seg3102.carhms.domain.trail.valueobjects.TrailSeason
import seg3102.carhms.domain.trail.valueobjects.TrailSector
import seg3102.carhms.domain.trail.valueobjects.TrailSurface
import seg3102.carhms.domain.trail.valueobjects.TrailType
import seg3102.carhms.stubs.InMemoryHikeRepository
import seg3102.carhms.stubs.InMemoryHikerRepository
import seg3102.carhms.stubs.InMemoryInvitationCodeRepository
import seg3102.carhms.stubs.InMemoryTrailRepository
import seg3102.carhms.stubs.InMemoryUserAccountRepository
import seg3102.carhms.stubs.MutableClock
import seg3102.carhms.stubs.StubDomainEventEmitter
import seg3102.carhms.stubs.StubEmailService
import seg3102.carhms.stubs.StubHikeFactory
import seg3102.carhms.stubs.StubHikerFactory
import seg3102.carhms.stubs.StubTrailFactory
import seg3102.carhms.stubs.StubUserAccountFactory
import seg3102.carhms.stubs.StubWeatherService
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

/**
 * Contexte partagé d'un scénario (injecté par PicoContainer dans chaque classe d'étapes).
 * Assemble les stubs (dépôts, fabriques, services, émetteur d'événements), les façades
 * et les implémentations des cas d'utilisation.
 */
class ContractWorld {
    // Stubs
    val clock = MutableClock().also { it.setTo(LocalDateTime.of(2026, 10, 1, 9, 0)) }
    val events = StubDomainEventEmitter()
    val emailService = StubEmailService()
    val weatherService = StubWeatherService()
    val hikeRepository = InMemoryHikeRepository()
    val hikerRepository = InMemoryHikerRepository()
    val invitationCodeRepository = InMemoryInvitationCodeRepository()
    val trailRepository = InMemoryTrailRepository()
    val userAccountRepository = InMemoryUserAccountRepository()
    val hikeFactory: HikeFactory = StubHikeFactory()
    val hikerFactory = StubHikerFactory()
    val trailFactory = StubTrailFactory()
    val userAccountFactory = StubUserAccountFactory()

    // Façades
    val hikeFacade = HikeFacadeImpl(hikeRepository, hikeFactory, events, clock)
    val memberFacade = MemberFacadeImpl(hikerRepository, invitationCodeRepository, hikerFactory, events, clock)
    val trailFacade = TrailFacadeImpl(trailRepository)
    val identityFacade = IdentityFacadeImpl(userAccountRepository, userAccountFactory)
    val notificationFacade = NotificationFacadeImpl()

    // Cas d'utilisation
    val createHike = CreateHikeImpl(hikeFacade, memberFacade, trailFacade)
    val closeHike = CloseHikeImpl(hikeFacade, memberFacade, notificationFacade, emailService)
    val signUpForHike = SignUpForHikeImpl(hikeFacade, memberFacade, notificationFacade, emailService)
    val cancelSignUp = CancelSignUpImpl(hikeFacade, memberFacade, notificationFacade, emailService)
    val browseHikes = BrowseHikesImpl(hikeFacade, memberFacade, trailFacade)
    val registerHiker = RegisterHikerImpl(memberFacade)
    val updateHiker = UpdateHikerImpl(memberFacade, identityFacade)
    val cancelHike = CancelHikeImpl(hikeFacade, memberFacade, identityFacade, notificationFacade, emailService)
    val sendHikeReminder = SendHikeReminderImpl(
        hikeFacade, trailFacade, memberFacade, notificationFacade, weatherService, emailService
    )

    // État du scénario
    val hikers = mutableMapOf<String, Hiker>()
    val hikes = mutableMapOf<String, Hike>()
    val trails = mutableMapOf<String, Trail>()
    var currentHike: Hike? = null
    var currentHiker: Hiker? = null
    var administratorId: UUID? = null
    var lastError: RuntimeException? = null
    var lastResult: Any? = null
    private var hikerSequence = 0

    fun now(): LocalDateTime = LocalDateTime.now(clock)

    /** Exécute une action et mémorise l'exception éventuelle (règle métier violée). */
    fun attempt(action: () -> Any?) {
        lastError = null
        lastResult = null
        try {
            lastResult = action()
        } catch (e: RuntimeException) {
            // Seules les violations de règles (exceptions d'exécution) sont mémorisées ;
            // NotImplementedError (implémentation vide) et AssertionError font échouer le scénario.
            lastError = e
        }
    }

    fun trail(
        name: String,
        difficulty: SkillLevel,
        season: TrailSeason = TrailSeason.ALL_YEAR
    ): Trail = trails.getOrPut(name) {
        trailRepository.save(
            trailFactory.createTrail(
                "NCC-${trails.size + 1}", name, TrailType.TRAIL, TrailSurface.DIRT, difficulty, season,
                TrailSector.GATINEAU_PARK, true, GeoPoint(45.5, -75.9), true
            )
        )
    }

    fun hiker(
        firstName: String,
        level: SkillLevel = SkillLevel.INTERMEDIATE,
        status: MembershipStatus = MembershipStatus.ACTIVE,
        lastName: String = "Membre"
    ): Hiker = hikers.getOrPut(firstName) {
        hikerSequence++
        val hiker = hikerFactory.createHiker(
            "${firstName.lowercase()}.$hikerSequence@example.ca",
            PersonalInfo(firstName, lastName, "613-555-0000", "1 Rue du Club"),
            LocalDate.of(1990, 1, 1),
            EmergencyContact("Contact $firstName", "613-555-1111"),
            level, true, null
        )
        hiker.changeMembershipStatus(status)
        hikerRepository.save(hiker)
    }

    fun administrator(): UUID = administratorId ?: UUID.randomUUID().also {
        userAccountRepository.save(
            userAccountFactory.createUserAccount(it, "admin@cairn.ca", PasswordHash("hash"), setOf(Role.ADMINISTRATOR))
        )
        administratorId = it
    }

    fun invitation(code: String, email: String) {
        invitationCodeRepository.save(InvitationCode(code, email, now()))
    }

    /** Crée une randonnée de test directement par la fabrique (mise en place du contexte). */
    fun hike(
        title: String,
        difficulty: SkillLevel,
        start: LocalDateTime,
        capacity: Int,
        deadline: LocalDateTime = start.minusDays(2),
        trailName: String = "Sentier de $title",
        organizer: Hiker = hiker("Organisateur", SkillLevel.EXPERT, lastName = "Cairn")
    ): Hike {
        val trail = trail(trailName, difficulty)
        val hike = hikeFactory.createHike(
            organizer.id, trail.id, difficulty, title, "Randonnée $title",
            HikeSchedule(start, 180, deadline), capacity, now()
        )
        hikeRepository.save(hike)
        hikes[title] = hike
        currentHike = hike
        return hike
    }

    /** Inscrit directement des randonneurs (mise en place) en passant par la racine de l'agrégat. */
    fun registerParticipants(hike: Hike, count: Int, prefix: String = "Participant"): List<Hiker> =
        (1..count).map {
            val h = hiker("$prefix-${hike.title}-${hike.registrations.size + 1}")
            hike.register(hikeFactory.createRegistration(h.id, now()), now())
            clock.setTo(now().plusSeconds(1))
            h
        }.also { hikeRepository.save(hike) }

    fun register(hike: Hike, hiker: Hiker) {
        hike.register(hikeFactory.createRegistration(hiker.id, now()), now())
        clock.setTo(now().plusSeconds(1))
        hikeRepository.save(hike)
    }

    fun requireHike(): Hike = currentHike ?: error("Aucune randonnée dans le contexte")
}
