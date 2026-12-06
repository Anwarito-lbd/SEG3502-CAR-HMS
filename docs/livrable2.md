<div align="center">

# CAR-HMS — Système de gestion des événements de randonnée du Cairn

## Livrable 2 : Domaine

**Équipe CairnTech (Équipe 12)**

</div>

## 1. Page couverture

| Élément | Information |
|---|---|
| Équipe | CairnTech (Équipe 12) |
| Produit / projet | CAR-HMS (Cairn Hiking Management System) |
| Numéro du livrable | Livrable 2 : Domaine |
| Date | Décembre 2026 |
| Cours | SEG 3502 — Projet de l'automne 2026, Université d'Ottawa |
| Professeurs | Prof. Boqi Chen et Prof. Kalonji Kalala |
| Dépôt GitHub | https://github.com/Anwarito-lbd/SEG3502-CAR-HMS |

| Membre | Numéro d'étudiant | Nom d'utilisateur GitHub |
|---|---|---|
| Anwar | 300254189 | `Anwarito-lbd` |
| Manasse | 300268472 | `mxnsbiaya` |

## 2. Sommaire exécutif

**Objet.** Ce document présente la conception tactique (DDD) du domaine du CAR-HMS : le modèle du domaine de chaque sous-domaine (entités, objets-valeurs, agrégats) et la réalisation des cas d'utilisation sous forme de collaborations d'objets du domaine. Il accompagne l'implémentation Kotlin du domaine et des contrats Cucumber exécutables du dépôt.

**Lecteurs visés.** Les professeurs et correcteurs du cours SEG 3502, la dirigeante du Club Cairn (Mme Ava Kami) et l'équipe de maintenance bénévole (M. Rio Valden).

**Résumé.** Le domaine est découpé en six sous-domaines ; chacun expose ses opérations par une façade, crée ses entités par des fabriques, les conserve par des dépôts et émet un événement de domaine pour chaque changement d'état. Les neuf commandes d'application du livrable 1 sont réalisées (diagrammes de niveaux 1 et 2) et implémentées, et les 28 scénarios Cucumber (162 étapes) s'exécutent avec succès par `./gradlew test`.

## 3. Description de l'équipe et des rôles

| Membre | Rôle | Tâches réalisées pour ce livrable | Heures | Part |
|---|---|---|---|---|
| Anwar | Architecte du domaine et développeur Kotlin | Modèle du domaine des sous-domaines Randonnées & inscriptions (cœur), Sentiers CCN et Notifications ; réalisations UC01 à UC05 (niveaux 1 et 2) ; implémentation des façades, fabriques et dépôts correspondants ; cas d'utilisation `CreateHikeImpl`, `CloseHikeImpl`, `SignUpForHikeImpl`, `CancelSignUpImpl`, `BrowseHikesImpl` ; workflow GitHub Actions (bonus). | ~25 h | 50 % |
| Manasse | Analyste des exigences et assurance qualité | Modèle du domaine des sous-domaines Membres & certifications, Identité et Rapports ; réalisations UC06 à UC09 (niveaux 1 et 2) ; cas d'utilisation `RegisterHikerImpl`, `UpdateHikerImpl`, `CancelHikeImpl`, `SendHikeReminderImpl` ; mise à jour des contrats, définitions d'étapes et stubs ; relecture du document. | ~25 h | 50 % |

**Répartition du travail.** Comme au livrable 1, le travail a été réparti à parts égales. Les hypothèses et décisions de conception (section 4) ont été discutées et validées ensemble lors de séances de modélisation conjointes.

## 4. Hypothèses et décisions de conception

### 4.1 Hypothèses

Les hypothèses H1 à H7 du livrable 1 restent valides (code d'invitation à usage unique, échelle ordonnée des habiletés avec la règle D ≤ L + 1, date limite horodatée en `America/Toronto`, expiration de la liste d'attente à la fermeture, cache local des sentiers CCN, météo non bloquante). Les hypothèses suivantes s'y ajoutent :

- **H8 — Saisons des sentiers.** `SUMMER` couvre du 1er mai au 31 octobre et `WINTER` du 1er décembre au 31 mars ; `ALL_YEAR` couvre toute l'année. Une randonnée ne peut être créée que si sa date de début tombe dans la saison du sentier.
- **H9 — Difficulté figée.** La difficulté d'une randonnée est celle du sentier au moment de la création ; elle est copiée dans la randonnée et ne change pas si la CCN reclasse le sentier par la suite.
- **H10 — Identité partagée.** Pour un membre du club, l'identifiant du compte utilisateur (`UserAccount`) est le même que celui du randonneur (`Hiker`). Un administrateur possède un compte avec le rôle `ADMINISTRATOR`, sans nécessairement être un randonneur.
- **H11 — Randonnées « ouvertes ».** Le catalogue public (UC05) affiche les randonnées `OPEN` et `FULL`, car une randonnée complète accepte encore des inscriptions en liste d'attente.
- **H12 — Rappel J-1.** Le rappel est envoyé la veille de la date de début (jour calendaire), une seule fois par randonnée, et uniquement aux inscriptions `CONFIRMED`.
- **H13 — Création dans le futur.** Une randonnée doit débuter après le moment de sa création, et l'organisateur doit avoir une adhésion `ACTIVE`.
- **H14 — Certification enregistrée.** Une certification ne peut pas être enregistrée si elle est déjà expirée, et sa date d'expiration doit suivre sa date de délivrance.

### 4.2 Décisions de conception

- **D1 — Agrégats.** Quatre agrégats portent les changements d'état : `Hike` (racine) contenant ses `Registration` ; `Hiker` (racine) contenant `EmergencyContact` et `LeaderCertification` ; `InvitationCode` (racine de son propre agrégat, car son cycle de vie émis → utilisé est indépendant de celui du randonneur) ; `Trail` (racine, copie en lecture seule du catalogue CCN). `UserAccount` et `TrailUsageReport` sont les racines des sous-domaines générique et de support.
- **D2 — Liste d'attente sans entité dédiée.** La liste d'attente FIFO n'est pas une entité : c'est la vue ordonnée (par `registeredAt`) des inscriptions `WAITLISTED` de l'agrégat `Hike`. La position est calculée et n'est pas stockée.
- **D3 — `Registration` est une entité** (identité propre, cycle de vie CONFIRMED / WAITLISTED / CANCELLED / WAITLIST_EXPIRED) interne à l'agrégat `Hike` ; ses transitions ne sont déclenchées que par la racine (`register`, `cancelRegistration`, `close`, `cancel`).
- **D4 — `LeaderCertification` est une entité** (identifiée par son numéro de certificat) interne à `Hiker`, multiplicité 0..1 ; la réémission d'une certification remplace la précédente. **`EmergencyContact` et `GeoPoint` sont des objets-valeurs** immuables remplacés en bloc.
- **D5 — Nouveau statut `WAITLIST_EXPIRED`.** Ajouté à `RegistrationStatus` pour concrétiser l'hypothèse H5 du livrable 1.
- **D6 — Références entre agrégats par identifiant.** `Hike.trailId` (1), `Hike.organizerId` (1), `Registration.hikerId` (1), `InvitationCode.usedBy` (0..1), `TrailUsageReport.trailId` (1) ; aucune référence d'objet ne traverse une frontière d'agrégat. Aucune association de multiplicité « plusieurs » ne traverse une frontière d'agrégat : la relation plusieurs-à-plusieurs entre randonneurs et randonnées est portée par l'entité `Registration` (avec son `hikerId`) à l'intérieur de `Hike`, ce qui évite d'avoir à stocker un ensemble d'ids de l'autre côté.
- **D7 — Une façade par sous-domaine.** `HikeFacade`, `MemberFacade`, `TrailFacade`, `NotificationFacade`, `IdentityFacade` et `ReportingFacade`. Les cas d'utilisation (`application.usecases.implementation`) orchestrent les façades ; une façade ne connaît pas les autres façades. Lorsqu'une règle concerne plusieurs agrégats (p. ex. la création d'une randonnée), le cas d'utilisation récupère les agrégats nécessaires par leurs façades et les passe en lecture seule à la façade qui modifie l'état.
- **D8 — Services de domaine.** Les règles qui portent sur plusieurs agrégats sont placées dans des services de domaine sans état : `HikeCreationPolicy` (saison, sentier permis, certification valide à la date et niveau suffisant), `SignUpEligibilityPolicy` (adhésion active, D ≤ L + 1), `LiabilityWaiverPolicy` (décharge et tuteur légal pour les mineurs), `MessageComposer` (contenu des courriels) et `TrailUsageCalculator` (rapport).
- **D9 — Objets-valeurs de résultat.** `HikeSchedule` regroupe début, durée et date limite et porte l'invariant des 2 semaines. `RegistrationOutcome` et `SignUpCancellationOutcome` décrivent le résultat d'une opération de l'agrégat (inscription créée, position, promotion, réouverture) pour que le cas d'utilisation choisisse le courriel à envoyer.
- **D10 — Événements de domaine.** Chaque changement d'état des postconditions est émis par la façade après la sauvegarde de l'agrégat, par l'interface `DomainEventEmitter` (`application.services`). Liste complète : `HikeCreated`, `RegistrationConfirmed`, `HikerWaitlisted`, `HikeBecameFull`, `RegistrationCancelled`, `HikerPromotedFromWaitlist`, `HikeReopened`, `HikeClosed`, `HikeCancelled`, `HikeReminderSent`, `HikerRegistered`, `InvitationCodeUsed`, `HikerProfileUpdated`, `MembershipStatusChanged`, `LeaderCertificationRegistered`.
- **D11 — Services extérieurs au domaine.** `EmailService`, `WeatherService` et `DomainEventEmitter` sont des interfaces du paquetage `application.services`. Les courriels sont envoyés par le cas d'utilisation (et non par le domaine) avec un contenu composé par `NotificationFacade`. Une panne du service météo (`WeatherServiceUnavailableException`) est interceptée par le cas d'utilisation, qui envoie alors le rappel sans avertissement.
- **D12 — Temps injecté.** Les façades reçoivent une horloge `java.time.Clock` (fuseau `America/Toronto`) afin que les règles temporelles (date limite, J-1) soient déterministes et testables.
- **D13 — Violations de règles.** Une règle métier violée lève une `DomainException` dont le message est destiné à l'acteur ; une ressource introuvable lève `EntityNotFoundException`. Les commandes qui retournent un `Boolean` retournent `true` en cas de succès.
- **D14 — Autorisation.** L'authentification (UC10/UC11) relève de Spring Security (livrable 3). Les droits propres au domaine sont vérifiés dans le domaine : seul l'organisateur assigné ou un administrateur peut annuler une randonnée (`Hike.cancel`), et seules les opérations administratives d'UC07 exigent `IdentityFacade.isAdministrator`.
- **D15 — Fermeture déclenchée de l'extérieur.** La fermeture (UC02) est une commande appelée par un planificateur (ou par un administrateur) ; l'agrégat refuse la fermeture tant que la date limite n'est pas échue. Après la fermeture, inscriptions et annulations individuelles sont refusées.
- **D16 — Hors portée du livrable 2.** Le statut `SUSPENDED_NO_LEADER` (bonus du livrable 1) et l'avertissement lors d'une baisse du niveau d'habileté ne sont pas modélisés : ils ne figurent pas dans les postconditions des contrats. `COMPLETED` est conservé dans `HikeStatus` pour la suite.
- **D17 — Mises à jour des contrats du livrable 1.** Dans `browse_hikes.feature`, la randonnée « Crête des Pins » sans place restante est maintenant `FULL` (elle était `OPEN`, ce qui contredisait l'invariant de capacité). Des vérifications d'événements de domaine ont été ajoutées, ainsi que trois scénarios : expiration de la liste d'attente à la fermeture, refus d'annulation par un randonneur non autorisé et refus d'un mineur sans tuteur légal.
- **D18 — Paquetages.** Chaque sous-domaine suit la structure `entities`, `valueobjects`, `events`, `factories`, `repositories`, `services`, `facade` ; `domain.common` contient `DomainEvent` et les exceptions. Les fabriques et dépôts sont des interfaces ; leurs implémentations sont des stubs dans les sources de test (`seg3102.carhms.stubs`).
- **D19 — Noyau partagé.** `SkillLevel` (objet-valeur du sous-domaine Membres) est réutilisé comme difficulté d'un sentier (`Trail.difficulty`), difficulté d'une randonnée (`Hike.difficulty`) et niveau maximal d'une certification, car les contrats utilisent la même échelle (BEGINNER à EXPERT) pour les trois. Les autres sous-domaines ne le référencent que par type, jamais par une entité.
- **D20 — Notifications sans agrégat.** Le sous-domaine Notifications ne conserve rien : aucun cas d'utilisation ne lit un courriel déjà envoyé. `EmailMessage` et `ReminderDetails` sont donc des objets-valeurs calculés par `MessageComposer`, et il n'y a ni entité, ni fabrique, ni dépôt, ni événement.
- **D21 — Rôles.** Le visiteur anonyme du livrable 1 n'a pas de compte : il n'a donc pas de `Role`. Les rôles d'un compte sont `HIKER`, `ORGANIZER` et `ADMINISTRATOR`, avec au moins un rôle par compte (invariant vérifié à la construction).

### 4.3 Corrections apportées au livrable 1

Les textes de départ du livrable 1 (fichiers `README.md` des paquetages `domain.*`, classes du squelette et contrats) ont été corrigés là où le modèle du livrable 2 les contredit. Les fichiers `README.md` ont été mis à jour en conséquence.

| Élément du livrable 1 | Correction au livrable 2 | Raison |
|---|---|---|
| README du sous-domaine Membres : `InvitationCode` objet-valeur | Entité, racine de son propre agrégat | Il a un cycle de vie (émis, puis utilisé) et un dépôt (D1). |
| README du sous-domaine Sentiers : `TrailDifficulty` (EASY à VERY_DIFFICULT) | `SkillLevel` partagé (D19) | Les contrats et la règle D ≤ L + 1 comparent sentier, randonnée et randonneur sur la même échelle. |
| README du sous-domaine Randonnées : `Capacity` objet-valeur | Attribut `capacity : Int` ; l'invariant « strictement positif » est vérifié par `Hike` | La capacité n'a pas de comportement propre. |
| Liste des statuts d'inscription (README) : CONFIRMED, WAITLISTED, CANCELLED | Ajout de `WAITLIST_EXPIRED` | L'hypothèse H5 et UC02 du livrable 1 prévoient ce statut terminal, absent de la liste (D5). |
| README du sous-domaine Notifications : `EmailNotification`, ports `EmailSenderPort` et `WeatherServicePort` | `EmailMessage` (objet-valeur), `EmailService` et `WeatherService` dans `application.services` | Les services extérieurs sont des interfaces de la couche application (énoncé, section 2). |
| README du sous-domaine Identité : `UserRole`, `HashedPassword`, `AuthToken`, rôle `VISITOR` | `Role`, `PasswordHash` ; pas de jeton ni de rôle visiteur | Les sessions relèvent de Spring Security (livrable 3) ; le visiteur n'a pas de compte (D21). |
| README du sous-domaine Sentiers : port `NccTrailDataProvider` | Reporté au livrable 3 | Les cas d'utilisation UC01 à UC09 ne lisent que le cache local ; `TrailFactory` et `TrailRepository` couvrent la synchronisation. |
| Classes `Hike`, `Hiker`, `Trail` du squelette (données mutables, ids générés par défaut) | Entités encapsulées, ids fournis par les fabriques, une classe par fichier dans les paquetages `entities`, `valueobjects`, etc. | Invariants protégés par les agrégats ; fabriques obligatoires pour créer les entités. |
| UC05, étape 4 : « met en valeur » les sorties compatibles | Pour un randonneur connecté, la consultation ne retourne que les sorties compatibles (`HikeSearchCriteria.hikerSkillLevel`) | Le contrat `browse_hikes.feature` exige que « Crête des Pins » (ADVANCED) soit absente pour un débutant. |
| Contrats | Voir D17 | Cohérence avec le modèle (FULL), événements, trois scénarios ajoutés. |

## 5. Modèle du domaine

**Conventions des diagrammes.** Le stéréotype `<<Racine>>` marque l'entité racine d'un agrégat, `<<Entité>>` une entité interne et `<<Objet-valeur>>` un objet-valeur (les énumérations sont des objets-valeurs). Chaque agrégat est regroupé dans un espace de noms `Agregat...`. À l'intérieur d'un agrégat, les associations sont des agrégations UML (losange vide `o--`). Une association entre agrégats différents est une référence par identifiant : l'attribut d'id figure dans la classe et la flèche pointillée `..>` est étiquetée par cet attribut. Les classes `<<Externe>>` appartiennent à un autre sous-domaine et ne sont montrées que pour la référence. Toutes les associations portent leurs multiplicités. Le premier diagramme de chaque sous-domaine est le diagramme du modèle (concepts, agrégats, associations) ; le second diagramme présente ses éléments tactiques avec leurs stéréotypes (`<<Façade>>`, `<<Fabrique>>`, `<<Dépôt>>`, `<<Service de domaine>>`, `<<Événement de domaine>>`) et les services applicatifs (`<<Service applicatif>>`) dont ils dépendent. `SkillLevel` est un objet-valeur partagé entre les sous-domaines Membres, Randonnées et Sentiers (noyau partagé, D19).

### 5.1 Sous-domaine cœur : Gestion des randonnées et inscriptions (`domain.hike`)

```mermaid
classDiagram
    direction LR
    namespace AgregatHike {
        class Hike {
            <<Racine>>
            +id : UUID
            +organizerId : UUID
            +trailId : String
            +difficulty : SkillLevel
            +title : String
            +description : String
            +capacity : Int
            +createdAt : LocalDateTime
            +closedBy : UUID [0..1]
            +closedAt : LocalDateTime [0..1]
            +reminderSentAt : LocalDateTime [0..1]
            +register(registration, now) RegistrationOutcome
            +cancelRegistration(hikerId, now) SignUpCancellationOutcome
            +close(closedBy, now) List~Registration~
            +cancel(reason, cancelledBy, byAdministrator, now) List~Registration~
            +markReminderSent(now)
            +confirmedRegistrations() List~Registration~
            +waitlist() List~Registration~
            +remainingSeats() Int
            +activeRegistrationOf(hikerId) Registration [0..1]
            +waitlistPositionOf(hikerId) Int [0..1]
            +isScheduledOn(date) Boolean
            +acceptsRegistrationChanges(now) Boolean
        }
        class Registration {
            <<Entité>>
            +id : UUID
            +hikerId : UUID
            +registeredAt : LocalDateTime
            +isActive : Boolean
        }
        class HikeSchedule {
            <<Objet-valeur>>
            +startDateTime : LocalDateTime
            +plannedDurationMinutes : Int
            +registrationDeadline : LocalDateTime
            +endDateTime : LocalDateTime
            +isDeadlinePassed(now) Boolean
        }
        class CancellationInfo {
            <<Objet-valeur>>
            +reason : String
            +cancelledBy : UUID
            +cancelledAt : LocalDateTime
        }
        class HikeStatus {
            <<Objet-valeur>>
            OPEN
            FULL
            CLOSED
            CANCELLED
            COMPLETED
        }
        class RegistrationStatus {
            <<Objet-valeur>>
            CONFIRMED
            WAITLISTED
            CANCELLED
            WAITLIST_EXPIRED
        }
    }
    class Trail {
        <<Externe>>
    }
    class Hiker {
        <<Externe>>
    }
    class SkillLevel {
        <<Externe>>
    }

    Hike "1" o-- "0..*" Registration : registrations
    Hike "1" o-- "1" HikeSchedule : schedule
    Hike "1" o-- "0..1" CancellationInfo : cancellation
    Hike "0..*" o-- "1" HikeStatus : status
    Registration "0..*" o-- "1" RegistrationStatus : status
    Hike "0..*" ..> "1" Trail : trailId
    Hike "0..*" ..> "1" Hiker : organizerId
    Registration "0..*" ..> "1" Hiker : hikerId
    Hike "0..*" --> "1" SkillLevel : difficulty
```

Objets-valeurs de service du sous-domaine (non persistés) : `RegistrationOutcome(registration, waitlistPosition, hikeBecameFull)`, `SignUpCancellationOutcome(cancelled, promoted, hikeReopened)` et `HikeSearchCriteria(trailIds, date, difficulty, hikerSkillLevel)`.

| Élément | Nom |
|---|---|
| Fabrique | `HikeFactory` : `createHike(...)`, `createRegistration(hikerId, registeredAt)` |
| Dépôt | `HikeRepository` : `find(id)`, `findAll()`, `save(hike)` |
| Services de domaine | `HikeCreationPolicy`, `SignUpEligibilityPolicy` |
| Façade | `HikeFacade` / `HikeFacadeImpl` |
| Événements | `HikeCreated`, `RegistrationConfirmed`, `HikerWaitlisted`, `HikeBecameFull`, `RegistrationCancelled`, `HikerPromotedFromWaitlist`, `HikeReopened`, `HikeClosed`, `HikeCancelled`, `HikeReminderSent` |

**Éléments tactiques : façade, fabrique, dépôt, services de domaine et événements** (les événements sont émis par la façade après la sauvegarde de l'agrégat ; `DomainEvent` porte `eventId` et `occurredOn`).

```mermaid
classDiagram
    direction LR
    class DomainEvent {
        <<Interface>>
        +eventId : UUID
        +occurredOn : LocalDateTime
    }
    class DomainEventEmitter {
        <<Service applicatif>>
        +emit(event)
    }
    class HikeFacade {
        <<Façade>>
        +createHike(hikeInfo, trail, organizer) UUID
        +signUpHiker(hikeId, hiker) RegistrationOutcome
        +cancelSignUp(hikeId, hikerId) SignUpCancellationOutcome
        +closeHike(hikeId, closedBy) List~UUID~
        +cancelHike(hikeId, cancelledBy, reason, byAdministrator) List~UUID~
        +findOpenHikes(criteria) List~Hike~
        +getHike(hikeId) Hike
        +recordReminderSent(hikeId) Hike
    }
    class HikeFacadeImpl {
        <<Façade>>
    }
    class HikeFactory {
        <<Fabrique>>
        +createHike(organizerId, trailId, difficulty, title, description, schedule, capacity, createdAt) Hike
        +createRegistration(hikerId, registeredAt) Registration
    }
    class HikeRepository {
        <<Dépôt>>
        +find(id) Hike [0..1]
        +findAll() List~Hike~
        +save(hike) Hike
    }
    class HikeCreationPolicy {
        <<Service de domaine>>
        +check(schedule, now, trail, organizer)
    }
    class SignUpEligibilityPolicy {
        <<Service de domaine>>
        +check(hiker, hike)
    }
    class Hike {
        <<Racine>>
    }
    class Registration {
        <<Entité>>
    }
    class RegistrationOutcome {
        <<Objet-valeur>>
        +registration : Registration
        +waitlistPosition : Int [0..1]
        +hikeBecameFull : Boolean
    }
    class SignUpCancellationOutcome {
        <<Objet-valeur>>
        +cancelled : Registration
        +promoted : Registration [0..1]
        +hikeReopened : Boolean
    }
    class HikeSearchCriteria {
        <<Objet-valeur>>
        +trailIds : Set~String~ [0..1]
        +date : LocalDate [0..1]
        +difficulty : SkillLevel [0..1]
        +hikerSkillLevel : SkillLevel [0..1]
    }
    class HikeCreated {
        <<Événement de domaine>>
        +hikeId : UUID
        +organizerId : UUID
        +trailId : String
    }
    class RegistrationConfirmed {
        <<Événement de domaine>>
        +hikeId : UUID
        +registrationId : UUID
        +hikerId : UUID
    }
    class HikerWaitlisted {
        <<Événement de domaine>>
        +hikeId : UUID
        +registrationId : UUID
        +hikerId : UUID
        +position : Int
    }
    class HikeBecameFull {
        <<Événement de domaine>>
        +hikeId : UUID
    }
    class RegistrationCancelled {
        <<Événement de domaine>>
        +hikeId : UUID
        +registrationId : UUID
        +hikerId : UUID
    }
    class HikerPromotedFromWaitlist {
        <<Événement de domaine>>
        +hikeId : UUID
        +registrationId : UUID
        +hikerId : UUID
    }
    class HikeReopened {
        <<Événement de domaine>>
        +hikeId : UUID
    }
    class HikeClosed {
        <<Événement de domaine>>
        +hikeId : UUID
        +closedBy : UUID [0..1]
        +expiredRegistrationIds : List~UUID~
    }
    class HikeCancelled {
        <<Événement de domaine>>
        +hikeId : UUID
        +cancelledBy : UUID
        +reason : String
        +cancelledRegistrationIds : List~UUID~
    }
    class HikeReminderSent {
        <<Événement de domaine>>
        +hikeId : UUID
    }

    HikeFacade <|.. HikeFacadeImpl
    HikeFacadeImpl --> "1" HikeRepository
    HikeFacadeImpl --> "1" HikeFactory
    HikeFacadeImpl --> "1" HikeCreationPolicy
    HikeFacadeImpl --> "1" SignUpEligibilityPolicy
    HikeFacadeImpl --> "1" DomainEventEmitter
    HikeFactory ..> Hike : crée
    HikeFactory ..> Registration : crée
    HikeRepository "1" ..> "0..*" Hike : stocke
    HikeFacadeImpl ..> RegistrationOutcome : retourne
    HikeFacadeImpl ..> SignUpCancellationOutcome : retourne
    HikeFacadeImpl ..> HikeSearchCriteria : reçoit
    DomainEvent <|.. HikeCreated
    HikeFacadeImpl ..> HikeCreated : émet
    DomainEvent <|.. RegistrationConfirmed
    HikeFacadeImpl ..> RegistrationConfirmed : émet
    DomainEvent <|.. HikerWaitlisted
    HikeFacadeImpl ..> HikerWaitlisted : émet
    DomainEvent <|.. HikeBecameFull
    HikeFacadeImpl ..> HikeBecameFull : émet
    DomainEvent <|.. RegistrationCancelled
    HikeFacadeImpl ..> RegistrationCancelled : émet
    DomainEvent <|.. HikerPromotedFromWaitlist
    HikeFacadeImpl ..> HikerPromotedFromWaitlist : émet
    DomainEvent <|.. HikeReopened
    HikeFacadeImpl ..> HikeReopened : émet
    DomainEvent <|.. HikeClosed
    HikeFacadeImpl ..> HikeClosed : émet
    DomainEvent <|.. HikeCancelled
    HikeFacadeImpl ..> HikeCancelled : émet
    DomainEvent <|.. HikeReminderSent
    HikeFacadeImpl ..> HikeReminderSent : émet
```

| Événement | Changement d'état (postcondition) | Cas d'utilisation |
|---|---|---|
| `HikeCreated` | randonnée créée à l'état OPEN | UC01 |
| `HikeClosed` | randonnée CLOSED, liste d'attente expirée | UC02 |
| `RegistrationConfirmed` / `HikerWaitlisted` | inscription CONFIRMED ou WAITLISTED | UC03 |
| `HikeBecameFull` | dernière place prise, randonnée FULL | UC03 |
| `RegistrationCancelled` | inscription CANCELLED | UC04 |
| `HikerPromotedFromWaitlist` | premier de la liste d'attente CONFIRMED | UC04 |
| `HikeReopened` | randonnée FULL redevient OPEN | UC04 |
| `HikeCancelled` | randonnée et inscriptions CANCELLED | UC08 |
| `HikeReminderSent` | rappel J-1 consigné | UC09 |

### 5.2 Sous-domaine de support : Membres et certifications (`domain.member`)

```mermaid
classDiagram
    direction LR
    namespace AgregatHiker {
        class Hiker {
            <<Racine>>
            +id : UUID
            +email : String
            +dateOfBirth : LocalDate
            +liabilityWaiverAccepted : Boolean
            +legalGuardianName : String [0..1]
            +fullName : String
            +updateProfile(info, contact, level)
            +changeMembershipStatus(status)
            +assignCertification(certification)
            +hasActiveMembership() Boolean
            +isLeaderOn(date) Boolean
        }
        class LeaderCertification {
            <<Entité>>
            +certificateNumber : String
            +issueDate : LocalDate
            +expirationDate : LocalDate
            +approvedBy : UUID
            +isValidOn(date) Boolean
            +allowsDifficulty(difficulty) Boolean
        }
        class PersonalInfo {
            <<Objet-valeur>>
            +firstName : String
            +lastName : String
            +phone : String
            +homeAddress : String
            +fullName : String
        }
        class EmergencyContact {
            <<Objet-valeur>>
            +name : String
            +phone : String
        }
        class SkillLevel {
            <<Objet-valeur>>
            BEGINNER
            INTERMEDIATE
            ADVANCED
            EXPERT
            +canAttempt(difficulty) Boolean
            +covers(difficulty) Boolean
        }
        class MembershipStatus {
            <<Objet-valeur>>
            ACTIVE
            EXPIRED
            SUSPENDED
        }
    }
    namespace AgregatInvitationCode {
        class InvitationCode {
            <<Racine>>
            +code : String
            +email : String
            +issuedAt : LocalDateTime
            +usedAt : LocalDateTime [0..1]
            +usedBy : UUID [0..1]
            +isUsed : Boolean
            +checkUsableBy(email)
            +markUsed(hikerId, at)
        }
    }
    class UserAccount {
        <<Externe>>
    }

    Hiker "1" o-- "1" PersonalInfo : personalInfo
    Hiker "1" o-- "1" EmergencyContact : emergencyContact
    Hiker "1" o-- "0..1" LeaderCertification : certification
    Hiker "0..*" o-- "1" SkillLevel : skillLevel
    Hiker "0..*" o-- "1" MembershipStatus : membershipStatus
    LeaderCertification "0..*" o-- "1" SkillLevel : maxOrganizerLevel
    InvitationCode "0..1" ..> "0..1" Hiker : usedBy
    LeaderCertification "0..*" ..> "1" UserAccount : approvedBy
```

| Élément | Nom |
|---|---|
| Fabrique | `HikerFactory` : `createHiker(...)`, `createLeaderCertification(...)` |
| Dépôts | `HikerRepository` : `find`, `findByEmail`, `save` ; `InvitationCodeRepository` : `findByCode`, `save` |
| Service de domaine | `LiabilityWaiverPolicy` |
| Façade | `MemberFacade` / `MemberFacadeImpl` |
| Événements | `HikerRegistered`, `InvitationCodeUsed`, `HikerProfileUpdated`, `MembershipStatusChanged`, `LeaderCertificationRegistered` |

**Éléments tactiques : façade, fabrique, dépôts, service de domaine et événements**

```mermaid
classDiagram
    direction LR
    class DomainEvent {
        <<Interface>>
        +eventId : UUID
        +occurredOn : LocalDateTime
    }
    class DomainEventEmitter {
        <<Service applicatif>>
        +emit(event)
    }
    class MemberFacade {
        <<Façade>>
        +registerHiker(hikerInfo) UUID
        +updateHikerProfile(profileInfo) Boolean
        +updateMembershipStatus(statusInfo) Boolean
        +registerLeaderCertification(certificationInfo) Boolean
        +getHiker(hikerId) Hiker
    }
    class MemberFacadeImpl {
        <<Façade>>
    }
    class HikerFactory {
        <<Fabrique>>
        +createHiker(email, personalInfo, dateOfBirth, emergencyContact, skillLevel, liabilityWaiverAccepted, legalGuardianName) Hiker
        +createLeaderCertification(certificateNumber, issueDate, expirationDate, maxOrganizerLevel, approvedBy) LeaderCertification
    }
    class HikerRepository {
        <<Dépôt>>
        +find(id) Hiker [0..1]
        +findByEmail(email) Hiker [0..1]
        +save(hiker) Hiker
    }
    class InvitationCodeRepository {
        <<Dépôt>>
        +findByCode(code) InvitationCode [0..1]
        +save(invitationCode) InvitationCode
    }
    class LiabilityWaiverPolicy {
        <<Service de domaine>>
        +check(dateOfBirth, waiverAccepted, legalGuardianName, today)
        +isMinor(dateOfBirth, today) Boolean
    }
    class Hiker {
        <<Racine>>
    }
    class LeaderCertification {
        <<Entité>>
    }
    class InvitationCode {
        <<Racine>>
    }
    class HikerRegistered {
        <<Événement de domaine>>
        +hikerId : UUID
        +email : String
    }
    class InvitationCodeUsed {
        <<Événement de domaine>>
        +code : String
        +hikerId : UUID
    }
    class HikerProfileUpdated {
        <<Événement de domaine>>
        +hikerId : UUID
    }
    class MembershipStatusChanged {
        <<Événement de domaine>>
        +hikerId : UUID
        +oldStatus : MembershipStatus
        +newStatus : MembershipStatus
        +changedBy : UUID
    }
    class LeaderCertificationRegistered {
        <<Événement de domaine>>
        +hikerId : UUID
        +certificateNumber : String
        +maxOrganizerLevel : SkillLevel
        +approvedBy : UUID
    }

    MemberFacade <|.. MemberFacadeImpl
    MemberFacadeImpl --> "1" HikerRepository
    MemberFacadeImpl --> "1" InvitationCodeRepository
    MemberFacadeImpl --> "1" HikerFactory
    MemberFacadeImpl --> "1" LiabilityWaiverPolicy
    MemberFacadeImpl --> "1" DomainEventEmitter
    HikerFactory ..> Hiker : crée
    HikerFactory ..> LeaderCertification : crée
    HikerRepository "1" ..> "0..*" Hiker : stocke
    InvitationCodeRepository "1" ..> "0..*" InvitationCode : stocke
    DomainEvent <|.. HikerRegistered
    MemberFacadeImpl ..> HikerRegistered : émet
    DomainEvent <|.. InvitationCodeUsed
    MemberFacadeImpl ..> InvitationCodeUsed : émet
    DomainEvent <|.. HikerProfileUpdated
    MemberFacadeImpl ..> HikerProfileUpdated : émet
    DomainEvent <|.. MembershipStatusChanged
    MemberFacadeImpl ..> MembershipStatusChanged : émet
    DomainEvent <|.. LeaderCertificationRegistered
    MemberFacadeImpl ..> LeaderCertificationRegistered : émet
```

| Événement | Changement d'état (postcondition) | Cas d'utilisation |
|---|---|---|
| `HikerRegistered` | compte randonneur créé avec adhésion ACTIVE | UC06 |
| `InvitationCodeUsed` | code d'invitation marqué utilisé | UC06 |
| `HikerProfileUpdated` | profil mis à jour | UC07 |
| `MembershipStatusChanged` | statut d'adhésion modifié | UC07 |
| `LeaderCertificationRegistered` | certification de chef de randonnée enregistrée | UC07 |

### 5.3 Sous-domaine de support : Intégration des sentiers CCN (`domain.trail`)

```mermaid
classDiagram
    direction LR
    namespace AgregatTrail {
        class Trail {
            <<Racine>>
            +id : String
            +name : String
            +hasParking : Boolean
            +isHikingPermitted : Boolean
            +isOpenForHikingOn(date) Boolean
        }
        class GeoPoint {
            <<Objet-valeur>>
            +latitude : Double
            +longitude : Double
        }
        class TrailType {
            <<Objet-valeur>>
            TRAIL
            MULTI_USE_PATH
        }
        class TrailSurface {
            <<Objet-valeur>>
            GRAVEL
            DIRT
            STONE_DUST
            ASPHALT
        }
        class TrailSeason {
            <<Objet-valeur>>
            ALL_YEAR
            SUMMER
            WINTER
            +includes(date) Boolean
        }
        class TrailSector {
            <<Objet-valeur>>
            GATINEAU_PARK
            GREENBELT
            URBAN_LANDS
        }
    }
    class SkillLevel {
        <<Externe>>
    }

    Trail "1" o-- "1" GeoPoint : startLocation
    Trail "0..*" o-- "1" TrailType : type
    Trail "0..*" o-- "1" TrailSurface : surface
    Trail "0..*" o-- "1" TrailSeason : season
    Trail "0..*" o-- "1" TrailSector : sector
    Trail "0..*" --> "1" SkillLevel : difficulty
```

| Élément | Nom |
|---|---|
| Fabrique | `TrailFactory` : `createTrail(...)` (synchronisation du cache CCN) |
| Dépôt | `TrailRepository` : `find`, `findByName`, `save` |
| Façade | `TrailFacade` / `TrailFacadeImpl` |
| Événements | aucun (les sentiers ne sont pas modifiés par les cas d'utilisation du livrable) |

**Éléments tactiques : façade, fabrique et dépôt.** Aucun service de domaine ni événement : aucun cas d'utilisation du livrable ne modifie un sentier (catalogue en lecture seule, voir D1).

```mermaid
classDiagram
    direction LR
    class TrailFacade {
        <<Façade>>
        +getTrail(trailId) Trail
        +findTrailIdsByName(name) Set~String~
    }
    class TrailFacadeImpl {
        <<Façade>>
    }
    class TrailFactory {
        <<Fabrique>>
        +createTrail(nccId, name, type, surface, difficulty, season, sector, hasParking, startLocation, isHikingPermitted) Trail
    }
    class TrailRepository {
        <<Dépôt>>
        +find(id) Trail [0..1]
        +findByName(name) List~Trail~
        +save(trail) Trail
    }
    class Trail {
        <<Racine>>
    }
    TrailFacade <|.. TrailFacadeImpl
    TrailFacadeImpl --> "1" TrailRepository
    TrailFactory ..> Trail : crée
    TrailRepository "1" ..> "0..*" Trail : stocke
```

### 5.4 Sous-domaine générique : Notifications et météo (`domain.notification`)

```mermaid
classDiagram
    direction LR
    class EmailMessage {
        <<Objet-valeur>>
        +subject : String
        +body : String
        +includesWeatherWarning : Boolean
    }
    class ReminderDetails {
        <<Objet-valeur>>
        +hikeTitle : String
        +startDateTime : LocalDateTime
        +trailName : String
        +meetingPoint : String
    }
    class WeatherForecast {
        <<Objet-valeur>>
        +summary : String
        +requiresWarning() Boolean
    }
    class WeatherCondition {
        <<Objet-valeur>>
        CLEAR
        CLOUDY
        RAIN
        SNOW
        STORM
    }
    class MessageComposer {
        <<Service de domaine>>
        +reminder(details, forecast) EmailMessage
        +signUpConfirmation(hikeTitle) EmailMessage
        +waitlistNotice(hikeTitle, position) EmailMessage
        +promotionNotice(hikeTitle) EmailMessage
        +cancellationNotice(hikeTitle, reason) EmailMessage
        +waitlistExpiredNotice(hikeTitle) EmailMessage
    }

    WeatherForecast "0..*" o-- "1" WeatherCondition : condition
    MessageComposer ..> ReminderDetails : utilise
    MessageComposer ..> "0..1" WeatherForecast : utilise
    MessageComposer ..> EmailMessage : crée
```

Ce sous-domaine générique ne contient que des objets-valeurs (aucun agrégat persistant). L'envoi effectif des courriels et l'appel à l'API météo sont des services extérieurs au domaine (`EmailService`, `WeatherService` dans `application.services`). Façade : `NotificationFacade` / `NotificationFacadeImpl`.

**Éléments tactiques : façade, service de domaine et services extérieurs.** Aucun agrégat, fabrique, dépôt ni événement : un courriel est un objet-valeur calculé et envoyé, jamais conservé (D20).

```mermaid
classDiagram
    direction LR
    class NotificationFacade {
        <<Façade>>
        +composeSignUpConfirmation(hikeTitle) EmailMessage
        +composeWaitlistNotice(hikeTitle, position) EmailMessage
        +composePromotionNotice(hikeTitle) EmailMessage
        +composeWaitlistExpiredNotice(hikeTitle) EmailMessage
        +composeCancellationNotice(hikeTitle, reason) EmailMessage
        +composeReminder(details, forecast) EmailMessage
    }
    class NotificationFacadeImpl {
        <<Façade>>
    }
    class MessageComposer {
        <<Service de domaine>>
    }
    class EmailService {
        <<Service applicatif>>
        +send(to, subject, body)
    }
    class WeatherService {
        <<Service applicatif>>
        +forecast(location, date) WeatherForecast
    }
    class WeatherServiceUnavailableException {
        <<Exception>>
    }
    class EmailMessage {
        <<Objet-valeur>>
    }
    class WeatherForecast {
        <<Objet-valeur>>
    }
    NotificationFacade <|.. NotificationFacadeImpl
    NotificationFacadeImpl --> "1" MessageComposer
    NotificationFacadeImpl ..> EmailMessage : retourne
    WeatherService ..> WeatherForecast : retourne
    WeatherService ..> WeatherServiceUnavailableException : lève en cas de panne
    EmailService ..> EmailMessage : transmet le contenu de
```

### 5.5 Sous-domaine générique : Authentification et sécurité (`domain.identity`)

```mermaid
classDiagram
    direction LR
    namespace AgregatUserAccount {
        class UserAccount {
            <<Racine>>
            +id : UUID
            +email : String
            +enabled : Boolean
            +hasRole(role) Boolean
            +grant(role)
        }
        class PasswordHash {
            <<Objet-valeur>>
            +value : String
        }
        class Role {
            <<Objet-valeur>>
            HIKER
            ORGANIZER
            ADMINISTRATOR
        }
    }
    class Hiker {
        <<Externe>>
    }

    UserAccount "1" o-- "1" PasswordHash : passwordHash
    UserAccount "0..*" o-- "1..*" Role : roles
    UserAccount "0..1" ..> "0..1" Hiker : id partagé
```

| Élément | Nom |
|---|---|
| Fabrique | `UserAccountFactory` |
| Dépôt | `UserAccountRepository` : `find`, `findByEmail`, `save` |
| Façade | `IdentityFacade` / `IdentityFacadeImpl` : `isAdministrator(userId)` |

**Éléments tactiques : façade, fabrique et dépôt.** Aucun événement : le livrable ne crée ni ne modifie de compte (l'authentification est au livrable 3).

```mermaid
classDiagram
    direction LR
    class IdentityFacade {
        <<Façade>>
        +isAdministrator(userId) Boolean
    }
    class IdentityFacadeImpl {
        <<Façade>>
    }
    class UserAccountFactory {
        <<Fabrique>>
        +createUserAccount(id, email, passwordHash, roles) UserAccount
    }
    class UserAccountRepository {
        <<Dépôt>>
        +find(id) UserAccount [0..1]
        +findByEmail(email) UserAccount [0..1]
        +save(account) UserAccount
    }
    class UserAccount {
        <<Racine>>
    }
    IdentityFacade <|.. IdentityFacadeImpl
    IdentityFacadeImpl --> "1" UserAccountRepository
    UserAccountFactory ..> UserAccount : crée
    UserAccountRepository "1" ..> "0..*" UserAccount : stocke
```

### 5.6 Sous-domaine de support : Rapports et statistiques (`domain.reporting`)

```mermaid
classDiagram
    direction LR
    namespace AgregatTrailUsageReport {
        class TrailUsageReport {
            <<Racine>>
            +id : UUID
            +trailId : String
            +generatedAt : LocalDateTime
        }
        class DateRange {
            <<Objet-valeur>>
            +start : LocalDate
            +end : LocalDate
            +contains(date) Boolean
        }
        class UsageMetrics {
            <<Objet-valeur>>
            +plannedHikes : Int
            +totalParticipants : Int
            +cancelledHikes : Int
        }
    }
    class HikeUsageRecord {
        <<Objet-valeur>>
        +hikeId : UUID
        +date : LocalDate
        +cancelled : Boolean
        +participants : Int
    }
    class Trail {
        <<Externe>>
    }
    class Hike {
        <<Externe>>
    }

    TrailUsageReport "1" o-- "1" DateRange : period
    TrailUsageReport "1" o-- "1" UsageMetrics : metrics
    TrailUsageReport "0..*" ..> "1" Trail : trailId
    HikeUsageRecord "0..1" ..> "1" Hike : hikeId
```

Service de domaine : `TrailUsageCalculator` ; façade : `ReportingFacade` / `ReportingFacadeImpl`. Le rapport (UC12) n'a pas de réalisation dans ce livrable ; seul son modèle est présenté.

**Éléments tactiques : façade et service de domaine.** Le rapport est un modèle de lecture calculé à la demande (UC12, hors réalisation) : ni dépôt, ni fabrique, ni événement.

```mermaid
classDiagram
    direction LR
    class ReportingFacade {
        <<Façade>>
        +buildTrailUsageReport(trailId, period, records) TrailUsageReport
    }
    class ReportingFacadeImpl {
        <<Façade>>
    }
    class TrailUsageCalculator {
        <<Service de domaine>>
        +compute(period, records) UsageMetrics
    }
    class TrailUsageReport {
        <<Racine>>
    }
    ReportingFacade <|.. ReportingFacadeImpl
    ReportingFacadeImpl --> "1" TrailUsageCalculator
    ReportingFacadeImpl ..> TrailUsageReport : crée
    TrailUsageCalculator ..> TrailUsageReport : alimente
```

## 6. Réalisations des cas d'utilisation

**Conventions.** Le **niveau 1** montre la collaboration entre l'acteur, l'implémentation du cas d'utilisation (`application.usecases.implementation`), les façades des sous-domaines et les services d'application (`EmailService`, `WeatherService`). Le **niveau 2** détaille l'intérieur de la façade qui modifie l'état : services de domaine, fabriques (création des entités), dépôts (récupération et sauvegarde), méthodes des agrégats et émission d'un événement de domaine par `DomainEventEmitter` pour chaque changement d'état des postconditions. Les cas d'utilisation Se connecter, Se déconnecter et Générer le rapport d'utilisation des sentiers ne sont pas réalisés, conformément à l'énoncé. `now` désigne l'instant fourni par l'horloge injectée (D12). Une règle violée lève une `DomainException` (D13) ; ces chemins d'erreur sont indiqués par des notes pour ne pas alourdir les diagrammes.

| Cas d'utilisation | Interface (L1) | Implémentation | Événements émis |
|---|---|---|---|
| UC01 Créer une randonnée | `CreateHike` | `CreateHikeImpl` | `HikeCreated` |
| UC02 Fermer une randonnée | `CloseHike` | `CloseHikeImpl` | `HikeClosed` |
| UC03 S'inscrire à une randonnée | `SignUpForHike` | `SignUpForHikeImpl` | `RegistrationConfirmed` ou `HikerWaitlisted`, `HikeBecameFull` |
| UC04 Annuler une inscription | `CancelSignUp` | `CancelSignUpImpl` | `RegistrationCancelled`, `HikerPromotedFromWaitlist` ou `HikeReopened` |
| UC05 Parcourir les randonnées | `BrowseHikes` | `BrowseHikesImpl` | aucun (requête) |
| UC06 Enregistrer un randonneur | `RegisterHiker` | `RegisterHikerImpl` | `HikerRegistered`, `InvitationCodeUsed` |
| UC07 Mettre à jour un randonneur | `UpdateHiker` | `UpdateHikerImpl` | `HikerProfileUpdated`, `MembershipStatusChanged`, `LeaderCertificationRegistered` |
| UC08 Annuler une randonnée | `CancelHike` | `CancelHikeImpl` | `HikeCancelled` |
| UC09 Envoyer un rappel de randonnée | `SendHikeReminder` | `SendHikeReminderImpl` | `HikeReminderSent` |

### 6.1 UC01 — Créer une randonnée

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor O as Organisateur
    participant UC as CreateHikeImpl
    participant TF as TrailFacade
    participant MF as MemberFacade
    participant HF as HikeFacade
    O->>UC: createHike(CreateHikeDto)
    UC->>TF: getTrail(trailId)
    TF-->>UC: trail
    UC->>MF: getHiker(organizerId)
    MF-->>UC: organizer
    UC->>HF: createHike(dto, trail, organizer)
    HF-->>UC: hikeId
    UC-->>O: hikeId
```

**Niveau 2**

```mermaid
sequenceDiagram
    autonumber
    participant UC as CreateHikeImpl
    participant HF as HikeFacadeImpl
    participant S as HikeSchedule
    participant P as HikeCreationPolicy
    participant T as Trail (lecture)
    participant OR as Hiker organisateur (lecture)
    participant F as HikeFactory
    participant H as Hike (racine)
    participant R as HikeRepository
    participant E as DomainEventEmitter
    UC->>HF: createHike(dto, trail, organizer)
    HF->>S: new(startDateTime, plannedDurationMinutes, registrationDeadline)
    Note over S: invariant : date limite au plus 2 semaines avant le début
    HF->>P: check(schedule, now, trail, organizer)
    P->>T: isOpenForHikingOn(startDate)
    P->>OR: hasActiveMembership()
    P->>OR: certification
    P->>P: isValidOn(startDate) et allowsDifficulty(trail.difficulty)
    Note over P: DomainException si une règle est violée
    HF->>F: createHike(organizerId, trailId, difficulty, title, description, schedule, capacity, now)
    F->>H: new Hike (status = OPEN)
    F-->>HF: hike
    HF->>R: save(hike)
    HF->>E: emit(HikeCreated(hikeId, organizerId, trailId))
    HF-->>UC: hike.id
```

### 6.2 UC02 — Fermer une randonnée

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor P as Planificateur ou Administrateur
    participant UC as CloseHikeImpl
    participant HF as HikeFacade
    participant NF as NotificationFacade
    participant MF as MemberFacade
    participant ES as EmailService
    P->>UC: closeHike(CloseHikeDto)
    UC->>HF: closeHike(hikeId, closedBy)
    HF-->>UC: expiredHikerIds
    opt liste d'attente non vide
        UC->>HF: getHike(hikeId)
        HF-->>UC: hike
        UC->>NF: composeWaitlistExpiredNotice(hike.title)
        NF-->>UC: message
        loop chaque randonneur dont l'attente a expiré
            UC->>MF: getHiker(hikerId)
            MF-->>UC: hiker
            UC->>ES: send(hiker.email, subject, body)
        end
    end
    UC-->>P: true
```

**Niveau 2**

```mermaid
sequenceDiagram
    autonumber
    participant UC as CloseHikeImpl
    participant HF as HikeFacadeImpl
    participant R as HikeRepository
    participant H as Hike (racine)
    participant RG as Registration en attente
    participant E as DomainEventEmitter
    UC->>HF: closeHike(hikeId, closedBy)
    HF->>R: find(hikeId)
    R-->>HF: hike
    HF->>H: close(closedBy, now)
    Note over H: exige OPEN ou FULL et date limite échue
    loop chaque inscription de waitlist()
        H->>RG: expire()
        Note over RG: status = WAITLIST_EXPIRED
    end
    H->>H: status = CLOSED, closedBy, closedAt
    H-->>HF: inscriptions expirées
    HF->>R: save(hike)
    HF->>E: emit(HikeClosed(hikeId, closedBy, expiredRegistrationIds))
    HF-->>UC: expiredHikerIds
```

### 6.3 UC03 — S'inscrire à une randonnée

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor RA as Randonneur
    participant UC as SignUpForHikeImpl
    participant MF as MemberFacade
    participant HF as HikeFacade
    participant NF as NotificationFacade
    participant ES as EmailService
    RA->>UC: signUpForHike(SignUpForHikeDto)
    UC->>MF: getHiker(hikerId)
    MF-->>UC: hiker
    UC->>HF: signUpHiker(hikeId, hiker)
    HF-->>UC: outcome (registration, waitlistPosition)
    UC->>HF: getHike(hikeId)
    HF-->>UC: hike
    alt inscription CONFIRMED
        UC->>NF: composeSignUpConfirmation(hike.title)
    else inscription WAITLISTED
        UC->>NF: composeWaitlistNotice(hike.title, waitlistPosition)
    end
    NF-->>UC: message
    UC->>ES: send(hiker.email, subject, body)
    UC-->>RA: SignUpResultDto
```

**Niveau 2**

```mermaid
sequenceDiagram
    autonumber
    participant UC as SignUpForHikeImpl
    participant HF as HikeFacadeImpl
    participant R as HikeRepository
    participant P as SignUpEligibilityPolicy
    participant F as HikeFactory
    participant H as Hike (racine)
    participant RG as Registration
    participant E as DomainEventEmitter
    UC->>HF: signUpHiker(hikeId, hiker)
    HF->>R: find(hikeId)
    R-->>HF: hike
    HF->>P: check(hiker, hike)
    Note over P: adhésion ACTIVE et D inférieur ou égal à L + 1
    HF->>F: createRegistration(hikerId, now)
    F->>RG: new Registration
    F-->>HF: registration
    HF->>H: register(registration, now)
    Note over H: exige OPEN ou FULL, date limite non échue, pas déjà inscrit
    alt status OPEN et places restantes
        H->>RG: confirm()
        opt dernière place prise
            H->>H: status = FULL
        end
    else randonnée FULL
        H->>RG: placeOnWaitlist()
    end
    H-->>HF: RegistrationOutcome
    HF->>R: save(hike)
    alt inscription CONFIRMED
        HF->>E: emit(RegistrationConfirmed)
    else inscription WAITLISTED
        HF->>E: emit(HikerWaitlisted(position))
    end
    opt la randonnée est devenue complète
        HF->>E: emit(HikeBecameFull)
    end
    HF-->>UC: RegistrationOutcome
```

### 6.4 UC04 — Annuler une inscription

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor RA as Randonneur
    participant UC as CancelSignUpImpl
    participant HF as HikeFacade
    participant MF as MemberFacade
    participant NF as NotificationFacade
    participant ES as EmailService
    RA->>UC: cancelSignUp(CancelSignUpDto)
    UC->>HF: cancelSignUp(hikeId, hikerId)
    HF-->>UC: outcome (cancelled, promoted)
    opt un randonneur a été repêché
        UC->>HF: getHike(hikeId)
        HF-->>UC: hike
        UC->>MF: getHiker(promoted.hikerId)
        MF-->>UC: promotedHiker
        UC->>NF: composePromotionNotice(hike.title)
        NF-->>UC: message
        UC->>ES: send(promotedHiker.email, subject, body)
    end
    UC-->>RA: true
```

**Niveau 2**

```mermaid
sequenceDiagram
    autonumber
    participant UC as CancelSignUpImpl
    participant HF as HikeFacadeImpl
    participant R as HikeRepository
    participant H as Hike (racine)
    participant RG as Registration annulée
    participant W as Registration en tête d'attente
    participant E as DomainEventEmitter
    UC->>HF: cancelSignUp(hikeId, hikerId)
    HF->>R: find(hikeId)
    R-->>HF: hike
    HF->>H: cancelRegistration(hikerId, now)
    Note over H: refus si CLOSED ou date limite échue
    H->>RG: cancel()
    opt l'inscription annulée était CONFIRMED
        alt liste d'attente non vide
            H->>W: confirm()
            Note over H: le statut FULL est conservé
        else liste d'attente vide et status FULL
            H->>H: status = OPEN
        end
    end
    H-->>HF: SignUpCancellationOutcome
    HF->>R: save(hike)
    HF->>E: emit(RegistrationCancelled)
    opt repêchage
        HF->>E: emit(HikerPromotedFromWaitlist)
    end
    opt réouverture
        HF->>E: emit(HikeReopened)
    end
    HF-->>UC: SignUpCancellationOutcome
```

### 6.5 UC05 — Parcourir les randonnées

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor V as Visiteur ou Randonneur
    participant UC as BrowseHikesImpl
    participant MF as MemberFacade
    participant TF as TrailFacade
    participant HF as HikeFacade
    V->>UC: browseHikes(BrowseHikesQueryDto)
    opt randonneur connecté
        UC->>MF: getHiker(connectedHikerId)
        MF-->>UC: hiker (skillLevel)
    end
    opt filtre par nom de sentier
        UC->>TF: findTrailIdsByName(trailName)
        TF-->>UC: trailIds
    end
    UC->>HF: findOpenHikes(HikeSearchCriteria)
    HF-->>UC: hikes triées par date
    loop chaque randonnée
        UC->>TF: getTrail(hike.trailId)
        TF-->>UC: trail
        UC->>MF: getHiker(hike.organizerId)
        MF-->>UC: organizer
        UC->>UC: HikeSummaryDto(trail.name, organizer.fullName, remainingSeats)
    end
    UC-->>V: List of HikeSummaryDto
```

**Niveau 2**

```mermaid
sequenceDiagram
    autonumber
    participant UC as BrowseHikesImpl
    participant HF as HikeFacadeImpl
    participant R as HikeRepository
    participant H as Hike
    participant SL as SkillLevel du randonneur
    UC->>HF: findOpenHikes(criteria)
    HF->>R: findAll()
    R-->>HF: hikes
    loop chaque randonnée
        HF->>H: status, trailId, isScheduledOn(date), difficulty
        opt critère de niveau du randonneur
            HF->>SL: canAttempt(hike.difficulty)
        end
    end
    HF->>HF: garder OPEN ou FULL, filtrer, trier par startDateTime
    HF-->>UC: hikes
    Note over HF: requête sans changement d'état, aucun événement émis
```

### 6.6 UC06 — Enregistrer un randonneur

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor V as Membre du club (visiteur)
    participant UC as RegisterHikerImpl
    participant MF as MemberFacade
    V->>UC: registerHiker(RegisterHikerDto)
    UC->>MF: registerHiker(dto)
    MF-->>UC: hikerId
    UC-->>V: hikerId
```

**Niveau 2**

```mermaid
sequenceDiagram
    autonumber
    participant UC as RegisterHikerImpl
    participant MF as MemberFacadeImpl
    participant IR as InvitationCodeRepository
    participant IC as InvitationCode (racine)
    participant HR as HikerRepository
    participant P as LiabilityWaiverPolicy
    participant F as HikerFactory
    participant HK as Hiker (racine)
    participant E as DomainEventEmitter
    UC->>MF: registerHiker(dto)
    MF->>IR: findByCode(invitationCode)
    IR-->>MF: invitation
    Note over MF: DomainException si le code est inconnu
    MF->>IC: checkUsableBy(email)
    MF->>HR: findByEmail(email)
    HR-->>MF: aucun randonneur
    MF->>P: check(dateOfBirth, waiverAccepted, legalGuardianName, today)
    Note over P: tuteur légal obligatoire si moins de 18 ans
    MF->>F: createHiker(email, personalInfo, dateOfBirth, emergencyContact, skillLevel, waiver, guardian)
    F->>HK: new Hiker (membershipStatus = ACTIVE)
    F-->>MF: hiker
    MF->>IC: markUsed(hiker.id, now)
    MF->>HR: save(hiker)
    MF->>IR: save(invitation)
    MF->>E: emit(HikerRegistered)
    MF->>E: emit(InvitationCodeUsed)
    MF-->>UC: hiker.id
```

### 6.7 UC07 — Mettre à jour un randonneur

L'interface `UpdateHiker` du livrable 1 offre trois commandes : mise à jour du profil (randonneur), modification du statut d'adhésion et enregistrement d'une certification (administrateur).

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor RA as Randonneur
    actor A as Administrateur
    participant UC as UpdateHikerImpl
    participant IF as IdentityFacade
    participant MF as MemberFacade
    RA->>UC: updateHikerProfile(UpdateHikerProfileDto)
    UC->>MF: updateHikerProfile(dto)
    MF-->>UC: true
    UC-->>RA: true
    A->>UC: updateMembershipStatus(UpdateMembershipStatusDto)
    UC->>IF: isAdministrator(updatedBy)
    IF-->>UC: true
    UC->>MF: updateMembershipStatus(dto)
    MF-->>UC: true
    UC-->>A: true
    A->>UC: registerLeaderCertification(RegisterCertificationDto)
    UC->>IF: isAdministrator(approvedBy)
    IF-->>UC: true
    UC->>MF: registerLeaderCertification(dto)
    MF-->>UC: true
    UC-->>A: true
```

**Niveau 2**

```mermaid
sequenceDiagram
    autonumber
    participant UC as UpdateHikerImpl
    participant IF as IdentityFacadeImpl
    participant UR as UserAccountRepository
    participant MF as MemberFacadeImpl
    participant HR as HikerRepository
    participant F as HikerFactory
    participant HK as Hiker (racine)
    participant LC as LeaderCertification
    participant E as DomainEventEmitter
    rect rgb(240, 248, 255)
        Note over UC,E: a) mise à jour du profil
        UC->>MF: updateHikerProfile(dto)
        MF->>HR: find(hikerId)
        HR-->>MF: hiker
        MF->>HK: updateProfile(PersonalInfo, EmergencyContact, skillLevel)
        MF->>HR: save(hiker)
        MF->>E: emit(HikerProfileUpdated)
    end
    rect rgb(255, 248, 240)
        Note over UC,E: b) statut d'adhésion
        UC->>IF: isAdministrator(updatedBy)
        IF->>UR: find(updatedBy)
        UR-->>IF: account
        IF-->>UC: account.hasRole(ADMINISTRATOR)
        UC->>MF: updateMembershipStatus(dto)
        MF->>HR: find(hikerId)
        HR-->>MF: hiker
        MF->>HK: changeMembershipStatus(status)
        MF->>HR: save(hiker)
        MF->>E: emit(MembershipStatusChanged(old, new, updatedBy))
    end
    rect rgb(240, 255, 240)
        Note over UC,E: c) certification de chef de randonnée
        UC->>IF: isAdministrator(approvedBy)
        IF-->>UC: true
        UC->>MF: registerLeaderCertification(dto)
        MF->>HR: find(hikerId)
        HR-->>MF: hiker
        MF->>F: createLeaderCertification(number, issueDate, expirationDate, maxLevel, approvedBy)
        F->>LC: new LeaderCertification
        F-->>MF: certification
        Note over MF: refus si la certification est déjà expirée
        MF->>HK: assignCertification(certification)
        MF->>HR: save(hiker)
        MF->>E: emit(LeaderCertificationRegistered)
    end
```

### 6.8 UC08 — Annuler une randonnée

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor O as Organisateur ou Administrateur
    participant UC as CancelHikeImpl
    participant IF as IdentityFacade
    participant HF as HikeFacade
    participant NF as NotificationFacade
    participant MF as MemberFacade
    participant ES as EmailService
    O->>UC: cancelHike(CancelHikeDto)
    UC->>IF: isAdministrator(cancelledBy)
    IF-->>UC: byAdministrator
    UC->>HF: cancelHike(hikeId, cancelledBy, reason, byAdministrator)
    HF-->>UC: affectedHikerIds
    UC->>HF: getHike(hikeId)
    HF-->>UC: hike
    UC->>NF: composeCancellationNotice(hike.title, reason)
    NF-->>UC: message
    loop chaque inscrit (confirmé ou en attente)
        UC->>MF: getHiker(hikerId)
        MF-->>UC: hiker
        UC->>ES: send(hiker.email, subject, body)
    end
    UC-->>O: true
```

**Niveau 2**

```mermaid
sequenceDiagram
    autonumber
    participant UC as CancelHikeImpl
    participant HF as HikeFacadeImpl
    participant R as HikeRepository
    participant H as Hike (racine)
    participant RG as Registration active
    participant E as DomainEventEmitter
    UC->>HF: cancelHike(hikeId, cancelledBy, reason, byAdministrator)
    HF->>R: find(hikeId)
    R-->>HF: hike
    HF->>H: cancel(reason, cancelledBy, byAdministrator, now)
    Note over H: exige organisateur assigné ou administrateur, motif non vide, randonnée non débutée
    loop chaque inscription CONFIRMED ou WAITLISTED
        H->>RG: cancel()
    end
    H->>H: status = CANCELLED, cancellation = CancellationInfo(reason, cancelledBy, now)
    H-->>HF: inscriptions annulées
    HF->>R: save(hike)
    HF->>E: emit(HikeCancelled(hikeId, cancelledBy, reason, registrationIds))
    HF-->>UC: affectedHikerIds
```

### 6.9 UC09 — Envoyer un rappel de randonnée

**Niveau 1**

```mermaid
sequenceDiagram
    autonumber
    actor S as Système (planificateur J-1)
    participant UC as SendHikeReminderImpl
    participant HF as HikeFacade
    participant TF as TrailFacade
    participant WS as WeatherService
    participant NF as NotificationFacade
    participant MF as MemberFacade
    participant ES as EmailService
    S->>UC: sendHikeReminder(SendHikeReminderDto)
    UC->>HF: recordReminderSent(hikeId)
    HF-->>UC: hike
    UC->>TF: getTrail(hike.trailId)
    TF-->>UC: trail
    UC->>WS: forecast(trail.startLocation, hikeDate)
    alt service météo disponible
        WS-->>UC: forecast
    else panne du service météo
        WS-->>UC: WeatherServiceUnavailableException
        Note over UC: forecast = null, rappel envoyé sans avertissement
    end
    UC->>NF: composeReminder(ReminderDetails, forecast)
    NF-->>UC: message (avec ou sans avertissement)
    loop chaque inscription CONFIRMED
        UC->>MF: getHiker(hikerId)
        MF-->>UC: hiker
        UC->>ES: send(hiker.email, subject, body)
    end
    UC-->>S: ReminderResultDto
```

**Niveau 2**

```mermaid
sequenceDiagram
    autonumber
    participant UC as SendHikeReminderImpl
    participant HF as HikeFacadeImpl
    participant R as HikeRepository
    participant H as Hike (racine)
    participant E as DomainEventEmitter
    participant NF as NotificationFacadeImpl
    participant MC as MessageComposer
    participant WF as WeatherForecast
    UC->>HF: recordReminderSent(hikeId)
    HF->>R: find(hikeId)
    R-->>HF: hike
    HF->>H: markReminderSent(now)
    Note over H: exige non annulée, départ le lendemain, rappel pas encore envoyé
    HF->>R: save(hike)
    HF->>E: emit(HikeReminderSent)
    HF-->>UC: hike
    UC->>NF: composeReminder(details, forecast)
    NF->>MC: reminder(details, forecast)
    opt forecast présent
        MC->>WF: requiresWarning()
        WF-->>MC: pluie ou neige prévue
    end
    MC-->>NF: EmailMessage(subject, body, includesWeatherWarning)
    NF-->>UC: message
```

## 7. Déclaration d'utilisation de l'IA générative

**Outil utilisé.** Grok Bot (assistant d'IA générative de l'application Grok Bot), utilisé du 4 au 6 décembre 2026. L'outil n'affiche pas de numéro de version de modèle.

**Conception (sections 4, 5 et 6).** Grok Bot a aussi été utilisé pour produire une première version de la conception : les hypothèses et décisions de conception, les diagrammes de classes du modèle du domaine et les diagrammes de séquence des réalisations de cas d'utilisation. On lui a fourni l'énoncé du livrable 2 ainsi que notre livrable 1 (sous-domaines, cas d'utilisation et contrats Cucumber) et on lui a demandé d'en dériver un modèle du domaine et des réalisations cohérents avec ces contrats. L'équipe a relu cette proposition, vérifié sa cohérence avec les exigences, le livrable 1 et les contrats, puis l'a approuvée.

**Parties du code concernées (sections 2 et 3 de l'énoncé).**

- Implémentation du modèle du domaine en Kotlin : entités, objets-valeurs, événements, interfaces des fabriques et des dépôts, services de domaine et façades des paquetages `domain.*`.
- Implémentations des cas d'utilisation du paquetage `application.usecases.implementation` et interfaces `application.services` (`EmailService`, `WeatherService`, `DomainEventEmitter`).
- Définitions d'étapes Cucumber (`src/test/kotlin/seg3102/carhms/contracts/steps`), exécuteur `RunCucumberTest` et stubs (`src/test/kotlin/seg3102/carhms/stubs`) : dépôts en mémoire, fabriques, services de courriel et de météo, émetteur d'événements et horloge contrôlable.
- Workflow GitHub Actions `.github/workflows/contrats.yml` (bonus).

**Ce qui a été demandé.** Traduire en Kotlin le modèle du domaine et les réalisations de cas d'utilisation décrits dans ce document, écrire les définitions d'étapes correspondant mot pour mot aux scénarios des fichiers `.feature`, écrire les stubs nécessaires et un workflow à déclenchement manuel avec délai d'expiration qui exécute `./gradlew test`.

**Vérification du résultat.**

- Exécution locale de `./gradlew test` : 28 scénarios et 162 étapes réussis, aucune étape indéfinie ou ambiguë.
- Vérification que les contrats échouent tous lorsque les implémentations des cas d'utilisation sont vides (premier commit), puis réussissent après l'implémentation (second commit).
- Relecture du code par l'équipe : correspondance des classes, méthodes et événements avec les diagrammes des sections 5 et 6, et des messages d'erreur avec les scénarios de refus.

## 8. Références

1. Commission de la capitale nationale (CCN), *Sentiers de la capitale nationale*, données ouvertes, NCC ArcGIS Hub.
2. E. Evans, *Domain-Driven Design: Tackling Complexity in the Heart of Software*, Addison-Wesley, 2003.
3. V. Vernon, *Implementing Domain-Driven Design*, Addison-Wesley, 2013.
4. E. Gamma, R. Helm, R. Johnson, J. Vlissides, *Design Patterns: Elements of Reusable Object-Oriented Software*, Addison-Wesley, 1994 (patron Façade).
5. SEG 3502, énoncé du livrable 2, automne 2026 : exemple de réalisation du domaine (dépôt `SEG3102-Fall2026/auction-system-tutorials`, branche `uc_realization`), accessible uniquement aux membres du cours.
6. Équipe CairnTech, *CAR-HMS — Livrable 1 : Analyse initiale du domaine et contrats Cucumber*, octobre 2026.
7. Club Cairn, *CAR-Req-01 : Exigences du CAR-HMS*, document client du projet SEG 3502, automne 2026.
8. Cucumber, *Gherkin Reference* et *Cucumber JVM*, https://cucumber.io/docs/.
9. Mermaid, *Class diagrams* et *Sequence diagrams*, https://mermaid.js.org/.
10. GitHub, *Manually running a workflow* et *workflow_dispatch*, https://docs.github.com/actions.
11. LLM Guidelines, *Declare usage*, https://llm-guidelines.org/guidelines/declare-usage/.

## Annexe A — Bonus : développement piloté par les tests avec intégration continue

Le workflow `.github/workflows/contrats.yml` compile le projet et exécute les contrats Cucumber avec `./gradlew test`. Il est déclenché **uniquement manuellement** (`workflow_dispatch`, onglet Actions) et ne s'exécute pas à chaque push. Le travail a un délai d'expiration de 15 minutes (`timeout-minutes: 15`) et l'étape de test un délai de 10 minutes. Les rapports de tests sont publiés comme artefact.

Ordre suivi (TDD) : le workflow, les définitions d'étapes, les stubs et des implémentations de cas d'utilisation vides ont été fusionnés dans `main` en premier ; la première exécution enregistre l'échec de tous les contrats. Les implémentations ont ensuite été ajoutées et une nouvelle exécution montre la réussite de tous les tests. Les exécutions en échec sont conservées.

Les précisions apportées ensuite au document (déclaration d'utilisation de l'IA et références) ne modifient pas le code. L'exécution la plus récente sur le dernier commit de `main` est consultable dans l'[onglet Actions](https://github.com/Anwarito-lbd/SEG3502-CAR-HMS/actions) du dépôt.

| Exécution | Commit testé | Lien |
|---|---|---|
| Première exécution : tous les contrats échouent | `271dc338a6a42b5bc16982400a655274e478727c` | https://github.com/Anwarito-lbd/SEG3502-CAR-HMS/actions/runs/47470794492 |
| Exécution où tous les tests réussissent après l'implémentation | `2555e31009a57e4e9ffb6afaa314789366980cc1` | https://github.com/Anwarito-lbd/SEG3502-CAR-HMS/actions/runs/47471028072 |
| Exécution réussie après les précisions du document (changement documentaire seulement) | `9931f603a5e887fe98839e0ac2bfc7faaa90bfa6` | https://github.com/Anwarito-lbd/SEG3502-CAR-HMS/actions/runs/47702587393 |
