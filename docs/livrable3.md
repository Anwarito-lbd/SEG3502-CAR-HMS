<div align="center">

# CAR-HMS — Système de gestion des événements de randonnée du Cairn

## Livrable 3 : Infrastructure et système complet

**Équipe CairnTech (Équipe 12)**

</div>

## 1. Page couverture

| Élément | Information |
|---|---|
| Équipe | CairnTech (Équipe 12) |
| Produit / projet | CAR-HMS (Cairn Hiking Management System) |
| Numéro du livrable | Livrable 3 |
| Date | 6 décembre 2026 |
| Cours | SEG 3502 — Université d'Ottawa |
| Professeurs | Prof. Boqi Chen et Prof. Kalonji Kalala |

| Membre | Numéro d'étudiant | Nom d'utilisateur GitHub |
|---|---|---|
| Anwar | 300254189 | `Anwarito-lbd` |
| Manasse | 300268472 | `mxnsbiaya` |

## 2. Résumé

**Objet.** Décrire l'infrastructure qui rend le domaine et la couche application du livrable 2 exécutables de bout en bout : interface Angular, API Spring Boot, persistance PostgreSQL, sécurité, services externes et carte.

**Lecteurs visés.** Les professeurs et correcteurs du cours SEG 3502, la dirigeante du Club Cairn (Mme Ava Kami) et l'équipe de maintenance bénévole (M. Rio Valden).

**Contenu.** Le document justifie les choix d'architecture au regard des attributs de qualité, décrit la concurrence et le déploiement Docker Compose, présente la maquette et les storyboards, déclare l'usage de l'IA générative, indique où placer la vidéo de démonstration et détaille la fonctionnalité bonus de la carte.

## 3. Description de l'équipe et des rôles

| Membre | Rôle | Tâches pour ce livrable | Heures | Part |
|---|---|---|---|---|
| Anwar | Architecture et backend | Responsable du cadrage backend (persistance, sécurité, services externes, planificateur) et de la relecture des contrats. | Non revendiquées | 50 % |
| Manasse | Application, interface et assurance | Responsable du cadrage de l'interface, des parcours de démonstration et de la relecture du document. | Non revendiquées | 50 % |

**Répartition.** La part reste égale, comme aux livrables 1 et 2. Les heures ne sont pas chiffrées : le code, l'interface, les maquettes et le présent document ont été produits par l'assistant décrit à la section 7, puis la responsabilité du dépôt et de la vérification reste partagée à parts égales. L'historique Git de ce livrable reflète cette passe d'implémentation unique plutôt qu'une série de commits manuels alternés.

## 4. Hypothèses

Les hypothèses H1 à H14 et les décisions D1 à D21 du livrable 2 restent en vigueur. S'y ajoutent les hypothèses et les modifications suivantes. Chaque changement du domaine ou de la couche application est justifié.

| Modification | Justification |
|---|---|
| Objet-valeur `MeetingPoint` sur l'agrégat `Hike`, champs facultatifs `meetingPointLatitude` / `meetingPointLongitude` sur `CreateHikeDto`, paramètre `meetingPoint` de `HikeFactory`. | La fonctionnalité bonus doit enregistrer le point de rencontre dans le domaine, pas seulement dans l'interface. Les contrats existants continuent de compiler : le paramètre a une valeur par défaut `null`. |
| Contrat `create_hike.feature` : la création nominale envoie un point de rencontre et vérifie qu'il est conservé. | L'énoncé du bonus demande la mise à jour du contrat `createHike`. Les autres scénarios ne fixent pas de point et restent valides. |
| `Hike.restore(...)` (visibilité `internal`). | L'agrégat protège ses transitions. L'adaptateur de persistance, dans le même module Gradle, doit reconstituer un agrégat déjà fermé, annulé ou avec des inscriptions historiques sans repasser par `register`. |
| `HikeFacade.findAll`, `TrailFacade.listTrails`, `MemberFacade.listHikers`, `TrailRepository.findAll`, `HikerRepository.findAll`. | Le planificateur, le rapport, l'administration et le formulaire de création ont besoin de lire l'ensemble des agrégats. Les dépôts du livrable 2 n'exposaient que la recherche unitaire ou par nom. Les stubs en mémoire ont été complétés et restent dans les sources de test. |
| `IdentityFacade` : recherche de compte, ouverture de compte, octroi de rôle. `IdentityFacadeImpl` reçoit la fabrique de comptes. | UC06 créait un randonneur sans compte. UC10 a besoin d'un compte dont l'identifiant est celui du randonneur (H10). La certification (UC07) doit pouvoir accorder le rôle `ORGANIZER`, sinon un membre certifié ne peut pas créer de sortie. |
| Nouveaux cas d'utilisation : `SignIn`, `OpenAccount`, `ConsultHikes`, `ListTrails`, `AccountView`, `ListHikers`, `GenerateTrailUsageReport`, `ScheduledHikeMaintenance`. Ports `PasswordHasher` et `TrailRouteCatalog`. | UC10, UC11 et UC12 n'avaient pas d'implémentation au livrable 2 (UC11 reste l'invalidation de session, côté adaptateur de sécurité, conformément à D14). Le rapport, le catalogue de sentiers, le détail public et le planificateur sont des commandes ou des requêtes : les contrôleurs les appellent et ne touchent ni les dépôts ni le domaine. |
| Champs ajoutés en fin de `HikeSummaryDto` (identifiant de sentier, point de rencontre, date limite, capacité, rappel déjà envoyé), tous avec valeur par défaut. | L'interface a besoin de ces informations. Les contrats de consultation ne construisent pas le DTO à la main et ne comparent pas ces champs : leur comportement est inchangé. |
| Correspondance des difficultés CCN : Easy → `BEGINNER`, Difficult → `ADVANCED`, Most Difficult → `EXPERT`. Saison « Year-Round » → `ALL_YEAR`, « Summer » → `SUMMER`, « Winter » → `WINTER`. | Le club n'a qu'une échelle (D19). « Difficult » est mappé sur `ADVANCED` pour que la règle D ≤ L + 1 soit observable : un débutant ne s'inscrit pas au sentier des Loups, un intermédiaire le peut. Les noms affichés (« Sentier des Loups », « Sentier du Mont King », etc.) sont les noms familiers du club ; le nom officiel CCN reste dans le GeoJSON (`nccNameFr`). |
| Les contrôleurs imposent l'identifiant de session comme acteur (`organizerId`, `hikerId`, `cancelledBy`, `approvedBy`). Le mot de passe du formulaire d'inscription n'entre pas dans `RegisterHikerDto`. | Le client ne doit pas choisir l'identité. Le mot de passe en clair ne traverse pas le DTO de membre déjà couvert par les contrats. |
| Session HTTP (cookie `SameSite=Lax`, HttpOnly), CSRF désactivé, rôles relus en base à chaque requête. | Déploiement same-origin derrière nginx : le cookie n'est pas envoyé en requête tierce. Relire les rôles permet à une certification d'organisateur de prendre effet sans nouvelle connexion. |
| Planificateur toutes les 5 minutes, premier passage 5 minutes après le démarrage, plus des commandes manuelles administrateur. | Une démo de 10 minutes ne doit pas voir les jeux de données se fermer tout seuls avant les boutons, tout en ayant un vrai planificateur. |
| L'URL météo est un champ volatile de l'adaptateur, initialisé par `CARHMS_WEATHER_BASE_URL`. | La démonstration de la panne change l'adresse sans redéployer. Le cas d'utilisation attrape déjà `WeatherServiceUnavailableException` (D11). |

Les stubs du livrable 2 (`seg3102.carhms.stubs`) sont conservés dans les sources de test. `./gradlew test` exécute toujours les contrats Cucumber, y compris le scénario de création mis à jour.

## 5. Justification architecturale

### 5.1 Attributs de qualité

| Attribut (exigences et livrable 1) | Mécanisme |
|---|---|
| Authentification | UC10 compare le mot de passe à une empreinte BCrypt (`PasswordHasher` / `BCryptPasswordHasher`). La réussite ouvre une session serveur. UC11 invalide cette session. Seuls `GET /api/hikes` et `GET /api/hikes/{id}` (randonnées ouvertes ou complètes), l'inscription d'un compte et la connexion sont anonymes. |
| Autorisation par rôle | Spring Security exige `ADMINISTRATOR` pour `/api/admin/**`, `ORGANIZER` pour créer une randonnée et lire le catalogue de sentiers, `ORGANIZER` ou `ADMINISTRATOR` pour annuler une sortie. Le domaine revérifie les règles qui lui appartiennent : seul l'organisateur assigné ou un administrateur annule une randonnée ; seules les opérations administratives d'UC07 passent par `IdentityFacade.isAdministrator`. Un filtre recharge les rôles depuis le compte à chaque requête. |
| Confidentialité des renseignements des randonneurs | Le mot de passe n'est stocké qu'en empreinte et n'est jamais renvoyé. Le catalogue public et la fiche publique exposent le titre, le sentier, l'organisateur, la difficulté, les places et la carte. Le téléphone, l'adresse et le contact d'urgence ne sortent que sur le profil du membre lui-même ou sur la liste administrateur. La liste des participants (noms et statuts) n'est visible que par l'organisateur de la sortie ou un administrateur. |
| Indisponibilité des services externes | Météo : `SendHikeReminderImpl` intercepte `WeatherServiceUnavailableException` et envoie le rappel sans alerte. Sentiers CCN : une réplique GeoJSON est commitée et chargée au démarrage ; l'exécution ne rappelle pas l'ArcGIS de la CCN. Courriel : Mailpit est un service local du Compose ; s'il refuse l'envoi, la transaction du cas d'utilisation est annulée et l'utilisateur voit l'erreur, plutôt qu'une inscription « confirmée » sans trace. |
| Intégrité des inscriptions et de la capacité | Les transitions restent dans l'agrégat `Hike` (places, FIFO, fermeture, annulation). Chaque commande d'application est exécutée dans une transaction Spring : un refus métier annule l'écriture. |
| Exactitude temporelle | L'horloge injectée est `America/Toronto`. Les formulaires envoient des `LocalDateTime` interprétés comme l'heure du club. Le rappel J-1 et la fermeture à la date limite utilisent cette horloge. |

### 5.2 Concurrence et déploiement

**Style retenu : application monopage (client riche) et API REST synchrone, avec un planificateur dans le même processus.**

L'interface Angular tient l'état d'écran et la carte. Les règles métier restent sur le serveur : le navigateur ne décide ni de la capacité, ni du rôle, ni de la météo. Une page serveur classique rendrait le choix du point de rencontre et le tracé beaucoup plus lourds, alors que le cours impose déjà Angular. Un bus de messages ou un deuxième processus pour le planificateur n'apporte rien à l'échelle du club : un seul backend suffit, et Compose reste un seul fichier. Les requêtes sont synchrones (REST JSON). Le planificateur appelle les mêmes commandes que les boutons d'administration (`ScheduledHikeMaintenance`), donc il n'existe pas un deuxième chemin métier.

```mermaid
flowchart LR
  navigateur["Navigateur"]
  frontend["frontend<br/>nginx + Angular"]
  backend["backend<br/>Spring Boot"]
  db[("db<br/>PostgreSQL")]
  mailpit["mailpit<br/>SMTP + boîte web"]
  meteo["Open-Meteo<br/>hors Compose"]
  osm["Tuiles OpenStreetMap<br/>hors Compose"]

  navigateur -->|"HTTP :80"| frontend
  frontend -->|"/api → :8080"| backend
  backend --> db
  backend -->|"SMTP :1025"| mailpit
  backend -->|"HTTPS prévisions"| meteo
  navigateur -->|"tuiles"| osm
```

Le navigateur ne parle qu'au conteneur `frontend`. Nginx sert les fichiers Angular et proxifie `/api` vers `backend`, ce qui garde le cookie de session sur la même origine. `db` n'est pas publié. Mailpit publie l'interface :8025 et le SMTP :1025. Le backend publie aussi :8081 pour un accès direct à l'API. Open-Meteo et les tuiles OpenStreetMap sont des services externes : les couper ne demande pas de les remplacer dans Compose (l'URL météo se change dans l'administration ; sans tuiles, le tracé et le point restent dans les données de l'API).

## 6. Conception de l'expérience utilisateur

La maquette décrit la coquille commune : en-tête selon le rôle, filtres du catalogue, liste des sorties, carte du sentier sélectionné.

![Maquette de la coquille et du catalogue](ux/wireframe.svg)

Les storyboards suivent les quatre parcours demandés. Les écrans réels reprennent cette disposition (liste et carte côte à côte, formulaire étroit pour la connexion et l'inscription).

![Storyboard Connexion](ux/storyboard-connexion.svg)

![Storyboard Déconnexion](ux/storyboard-deconnexion.svg)

![Storyboard Créer une randonnée](ux/storyboard-creer-randonnee.svg)

![Storyboard S'inscrire à une randonnée](ux/storyboard-inscription-randonnee.svg)

## 7. Déclaration relative à l'IA générative

L'implémentation de ce livrable n'a pas été écrite à la main par l'équipe.

| Élément | Détail |
|---|---|
| Outils | Grok Bot (assistant IA de Cursor, famille Grok) et l'agent cloud Grok Build, qui a écrit le code, l'interface, les maquettes SVG, le fichier Compose et le présent document dans le dépôt. |
| Périmètre | Couche infrastructure (persistance JPA, sécurité, adaptateurs météo, courriel et sentiers CCN, planificateur, contrôleurs), modifications du domaine et de l'application listées à la section 4, application Angular, documentation et scénario de démonstration. Les contrats Cucumber du livrable 2 ont été conservés ; seul le scénario nominal de création a été étendu pour le point de rencontre. |
| Vérification | `./gradlew test` exécute les contrats. `npm run build` dans `frontend/` produit l'application. Le fonctionnement de bout en bout est vérifié par `docker compose up` et les parcours décrits dans le README (connexion, inscription, consultation, création avec carte, rappel avec météo coupée). L'équipe reste responsable de visionner le résultat et d'enregistrer la vidéo. |

Référence de déclaration : [llm-guidelines.org — Declare usage](https://llm-guidelines.org/guidelines/declare-usage/).

## 8. Démonstration

Lien de la vidéo (à compléter par l'équipe après enregistrement, environ 10 minutes) :

**[Lien à compléter : vidéo de démonstration]**

Le découpage suggéré, qui couvre chaque cas d'utilisation, la panne météo et la carte, est dans le README à la racine (« Scénario de démonstration »). Les comptes, les codes d'invitation, les boutons du planificateur et le basculement de l'URL météo y sont aussi.

## 9. Fonctionnalité bonus : Carte de randonnée

| Modification | Justification |
|---|---|
| `MeetingPoint` dans l'agrégat `Hike`, renseigné à la création et persisté (`meeting_latitude`, `meeting_longitude`). | Le point de rencontre est un fait de la sortie, pas un détail d'affichage. Il survit au changement de fournisseur de carte. |
| `CreateHikeDto` et `HikeFactory` transportent ce point. Le contrat nominal de création le fixe à 45.53397, -75.94345 (départ réel du sentier des Loups / « Des Loups », sentier 62) et vérifie la relecture. | L'énoncé exige que le contrat `createHike` suive le modèle. Les scénarios d'échec ne créent rien, donc ils n'imposent pas de point. |
| Port `TrailRouteCatalog` (`application.services`), adaptateur `NccTrailRouteCatalog` qui lit le GeoJSON commité. | Le tracé est une donnée publiée par la CCN, distincte du point de rencontre. Le domaine `Trail` garde le point de départ et les attributs métier ; la polyligne ne fuit pas dans les règles de capacité ou de saison. |
| Adaptateur `LeafletOsmAdapter` dans `frontend/src/app/map/`, derrière le port `TrailMapPort`. Le composant `app-trail-map` ne connaît pas Leaflet. | Remplacer Leaflet ou OpenStreetMap ne change que cet adaptateur. Aucune classe du domaine ou de l'application n'importe une bibliothèque de carte. Les tuiles sont demandées par le navigateur, pas par le backend. |
| Catalogue, fiche et formulaire de création affichent le tracé. Le formulaire est interactif : un clic enregistre le point, repris ensuite par les autres utilisateurs sur la fiche et le catalogue. | C'est le comportement demandé : voir le sentier, choisir le lieu de rendez-vous, le montrer aux autres. |

Le jeu de données cite la couche *Paths and Trails* de la CCN (voir les références). Huit sentiers du parc de la Gatineau sont répliqués, avec une géométrie simplifiée pour tenir dans le dépôt.

## 10. Références

1. Commission de la capitale nationale, couche « Paths and Trails », ArcGIS FeatureServer. https://services2.arcgis.com/WLyMuW006nKOfa5Z/arcgis/rest/services/NCC_Paths_and_Trails/FeatureServer/1 — relevé du 6 décembre 2026, extrait dans `src/main/resources/ncc/gatineau-trails.geojson`.
2. Commission de la capitale nationale, cartes des sentiers du parc de la Gatineau. https://ncc-ccn.gc.ca/places/gatineau-park-trails-map
3. Open-Meteo, API de prévisions. https://open-meteo.com/
4. OpenStreetMap, tuiles et droits. https://www.openstreetmap.org/copyright
5. Leaflet. https://leafletjs.com/
6. Mailpit. https://mailpit.axllent.org/
7. Evans, Eric (2003). *Domain-Driven Design*. Addison-Wesley.
8. Documentation Spring Boot et Spring Security. https://spring.io/projects/spring-boot
9. Documentation Angular. https://angular.dev/
10. Déclaration de l'usage d'IA générative en génie logiciel. https://llm-guidelines.org/guidelines/declare-usage/
