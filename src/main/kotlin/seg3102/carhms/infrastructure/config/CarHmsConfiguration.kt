package seg3102.carhms.infrastructure.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.annotation.EnableTransactionManagement
import org.springframework.transaction.support.TransactionTemplate
import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.services.PasswordHasher
import seg3102.carhms.application.services.TrailRouteCatalog
import seg3102.carhms.application.services.WeatherService
import seg3102.carhms.application.usecases.AccountView
import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.application.usecases.CancelHike
import seg3102.carhms.application.usecases.CancelSignUp
import seg3102.carhms.application.usecases.CloseHike
import seg3102.carhms.application.usecases.ConsultHikes
import seg3102.carhms.application.usecases.CreateHike
import seg3102.carhms.application.usecases.GenerateTrailUsageReport
import seg3102.carhms.application.usecases.ListHikers
import seg3102.carhms.application.usecases.ListTrails
import seg3102.carhms.application.usecases.OpenAccount
import seg3102.carhms.application.usecases.RegisterHiker
import seg3102.carhms.application.usecases.ScheduledHikeMaintenance
import seg3102.carhms.application.usecases.SendHikeReminder
import seg3102.carhms.application.usecases.SignIn
import seg3102.carhms.application.usecases.SignUpForHike
import seg3102.carhms.application.usecases.UpdateHiker
import seg3102.carhms.application.usecases.implementation.AccountViewImpl
import seg3102.carhms.application.usecases.implementation.BrowseHikesImpl
import seg3102.carhms.application.usecases.implementation.CancelHikeImpl
import seg3102.carhms.application.usecases.implementation.CancelSignUpImpl
import seg3102.carhms.application.usecases.implementation.CloseHikeImpl
import seg3102.carhms.application.usecases.implementation.ConsultHikesImpl
import seg3102.carhms.application.usecases.implementation.CreateHikeImpl
import seg3102.carhms.application.usecases.implementation.GenerateTrailUsageReportImpl
import seg3102.carhms.application.usecases.implementation.ListHikersImpl
import seg3102.carhms.application.usecases.implementation.ListTrailsImpl
import seg3102.carhms.application.usecases.implementation.OpenAccountImpl
import seg3102.carhms.application.usecases.implementation.RegisterHikerImpl
import seg3102.carhms.application.usecases.implementation.ScheduledHikeMaintenanceImpl
import seg3102.carhms.application.usecases.implementation.SendHikeReminderImpl
import seg3102.carhms.application.usecases.implementation.SignInImpl
import seg3102.carhms.application.usecases.implementation.SignUpForHikeImpl
import seg3102.carhms.application.usecases.implementation.UpdateHikerImpl
import seg3102.carhms.domain.hike.facade.HikeFacade
import seg3102.carhms.domain.hike.facade.HikeFacadeImpl
import seg3102.carhms.domain.hike.factories.HikeFactory
import seg3102.carhms.domain.hike.repositories.HikeRepository
import seg3102.carhms.domain.identity.facade.IdentityFacade
import seg3102.carhms.domain.identity.facade.IdentityFacadeImpl
import seg3102.carhms.domain.identity.factories.UserAccountFactory
import seg3102.carhms.domain.identity.repositories.UserAccountRepository
import seg3102.carhms.domain.member.facade.MemberFacade
import seg3102.carhms.domain.member.facade.MemberFacadeImpl
import seg3102.carhms.domain.member.factories.HikerFactory
import seg3102.carhms.domain.member.repositories.HikerRepository
import seg3102.carhms.domain.member.repositories.InvitationCodeRepository
import seg3102.carhms.domain.notification.facade.NotificationFacade
import seg3102.carhms.domain.notification.facade.NotificationFacadeImpl
import seg3102.carhms.domain.reporting.facade.ReportingFacade
import seg3102.carhms.domain.reporting.facade.ReportingFacadeImpl
import seg3102.carhms.domain.trail.facade.TrailFacade
import seg3102.carhms.domain.trail.facade.TrailFacadeImpl
import seg3102.carhms.domain.trail.repositories.TrailRepository
import java.time.Clock
import java.time.ZoneId

@Configuration
@EnableScheduling
@EnableTransactionManagement
class CarHmsConfiguration {
    @Bean
    fun clock(): Clock = Clock.system(ZoneId.of("America/Toronto"))

    @Bean
    fun transactionTemplate(manager: PlatformTransactionManager): TransactionTemplate = TransactionTemplate(manager)

    @Bean
    fun hikeFacade(
        hikeRepository: HikeRepository,
        hikeFactory: HikeFactory,
        eventEmitter: DomainEventEmitter,
        clock: Clock
    ): HikeFacade = HikeFacadeImpl(hikeRepository, hikeFactory, eventEmitter, clock)

    @Bean
    fun memberFacade(
        hikerRepository: HikerRepository,
        invitationCodeRepository: InvitationCodeRepository,
        hikerFactory: HikerFactory,
        eventEmitter: DomainEventEmitter,
        clock: Clock
    ): MemberFacade = MemberFacadeImpl(hikerRepository, invitationCodeRepository, hikerFactory, eventEmitter, clock)

    @Bean
    fun trailFacade(trailRepository: TrailRepository): TrailFacade = TrailFacadeImpl(trailRepository)

    @Bean
    fun identityFacade(
        userAccountRepository: UserAccountRepository,
        userAccountFactory: UserAccountFactory
    ): IdentityFacade = IdentityFacadeImpl(userAccountRepository, userAccountFactory)

    @Bean
    fun notificationFacade(): NotificationFacade = NotificationFacadeImpl()

    @Bean
    fun reportingFacade(clock: Clock): ReportingFacade = ReportingFacadeImpl(clock)

    @Bean
    fun createHike(
        hikeFacade: HikeFacade,
        memberFacade: MemberFacade,
        trailFacade: TrailFacade,
        transactions: PlatformTransactionManager
    ): CreateHike = tx(CreateHike::class.java, CreateHikeImpl(hikeFacade, memberFacade, trailFacade), transactions)

    @Bean
    fun closeHike(
        hikeFacade: HikeFacade,
        memberFacade: MemberFacade,
        notificationFacade: NotificationFacade,
        emailService: EmailService,
        transactions: PlatformTransactionManager
    ): CloseHike = tx(
        CloseHike::class.java,
        CloseHikeImpl(hikeFacade, memberFacade, notificationFacade, emailService),
        transactions
    )

    @Bean
    fun signUpForHike(
        hikeFacade: HikeFacade,
        memberFacade: MemberFacade,
        notificationFacade: NotificationFacade,
        emailService: EmailService,
        transactions: PlatformTransactionManager
    ): SignUpForHike = tx(
        SignUpForHike::class.java,
        SignUpForHikeImpl(hikeFacade, memberFacade, notificationFacade, emailService),
        transactions
    )

    @Bean
    fun cancelSignUp(
        hikeFacade: HikeFacade,
        memberFacade: MemberFacade,
        notificationFacade: NotificationFacade,
        emailService: EmailService,
        transactions: PlatformTransactionManager
    ): CancelSignUp = tx(
        CancelSignUp::class.java,
        CancelSignUpImpl(hikeFacade, memberFacade, notificationFacade, emailService),
        transactions
    )

    @Bean
    fun browseHikes(
        hikeFacade: HikeFacade,
        memberFacade: MemberFacade,
        trailFacade: TrailFacade,
        transactions: PlatformTransactionManager
    ): BrowseHikes = tx(
        BrowseHikes::class.java,
        BrowseHikesImpl(hikeFacade, memberFacade, trailFacade),
        transactions
    )

    @Bean
    fun registerHiker(memberFacade: MemberFacade, transactions: PlatformTransactionManager): RegisterHiker =
        tx(RegisterHiker::class.java, RegisterHikerImpl(memberFacade), transactions)

    @Bean
    fun updateHiker(
        memberFacade: MemberFacade,
        identityFacade: IdentityFacade,
        transactions: PlatformTransactionManager
    ): UpdateHiker = tx(UpdateHiker::class.java, UpdateHikerImpl(memberFacade, identityFacade), transactions)

    @Bean
    fun cancelHike(
        hikeFacade: HikeFacade,
        memberFacade: MemberFacade,
        identityFacade: IdentityFacade,
        notificationFacade: NotificationFacade,
        emailService: EmailService,
        transactions: PlatformTransactionManager
    ): CancelHike = tx(
        CancelHike::class.java,
        CancelHikeImpl(hikeFacade, memberFacade, identityFacade, notificationFacade, emailService),
        transactions
    )

    @Bean
    fun sendHikeReminder(
        hikeFacade: HikeFacade,
        trailFacade: TrailFacade,
        memberFacade: MemberFacade,
        notificationFacade: NotificationFacade,
        weatherService: WeatherService,
        emailService: EmailService,
        transactions: PlatformTransactionManager
    ): SendHikeReminder = tx(
        SendHikeReminder::class.java,
        SendHikeReminderImpl(hikeFacade, trailFacade, memberFacade, notificationFacade, weatherService, emailService),
        transactions
    )

    @Bean
    fun signIn(
        identityFacade: IdentityFacade,
        passwordHasher: PasswordHasher,
        transactions: PlatformTransactionManager
    ): SignIn = tx(SignIn::class.java, SignInImpl(identityFacade, passwordHasher), transactions)

    @Bean
    fun openAccount(
        identityFacade: IdentityFacade,
        passwordHasher: PasswordHasher,
        transactions: PlatformTransactionManager
    ): OpenAccount = tx(OpenAccount::class.java, OpenAccountImpl(identityFacade, passwordHasher), transactions)

    @Bean
    fun generateTrailUsageReport(
        hikeFacade: HikeFacade,
        trailFacade: TrailFacade,
        reportingFacade: ReportingFacade,
        identityFacade: IdentityFacade,
        transactions: PlatformTransactionManager
    ): GenerateTrailUsageReport = tx(
        GenerateTrailUsageReport::class.java,
        GenerateTrailUsageReportImpl(hikeFacade, trailFacade, reportingFacade, identityFacade),
        transactions
    )

    @Bean
    fun consultHikes(
        hikeFacade: HikeFacade,
        memberFacade: MemberFacade,
        trailFacade: TrailFacade,
        identityFacade: IdentityFacade,
        trailRouteCatalog: TrailRouteCatalog,
        clock: Clock,
        transactions: PlatformTransactionManager
    ): ConsultHikes = tx(
        ConsultHikes::class.java,
        ConsultHikesImpl(hikeFacade, memberFacade, trailFacade, identityFacade, trailRouteCatalog, clock),
        transactions
    )

    @Bean
    fun listTrails(
        trailFacade: TrailFacade,
        trailRouteCatalog: TrailRouteCatalog,
        transactions: PlatformTransactionManager
    ): ListTrails = tx(ListTrails::class.java, ListTrailsImpl(trailFacade, trailRouteCatalog), transactions)

    @Bean
    fun accountView(
        identityFacade: IdentityFacade,
        memberFacade: MemberFacade,
        transactions: PlatformTransactionManager
    ): AccountView = tx(AccountView::class.java, AccountViewImpl(identityFacade, memberFacade), transactions)

    @Bean
    fun listHikers(
        identityFacade: IdentityFacade,
        memberFacade: MemberFacade,
        transactions: PlatformTransactionManager
    ): ListHikers = tx(ListHikers::class.java, ListHikersImpl(identityFacade, memberFacade), transactions)

    @Bean
    fun scheduledHikeMaintenance(
        hikeFacade: HikeFacade,
        closeHike: CloseHike,
        sendHikeReminder: SendHikeReminder,
        clock: Clock
    ): ScheduledHikeMaintenance = ScheduledHikeMaintenanceImpl(hikeFacade, closeHike, sendHikeReminder, clock)

    private fun <T : Any> tx(type: Class<T>, target: T, transactions: PlatformTransactionManager): T =
        UseCaseTransactions.proxy(type, target, transactions)
}
