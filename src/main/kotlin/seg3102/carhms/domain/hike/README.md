# Sous-domaine : Gestion des Randonnées & Inscriptions (Hike & Registration)
**Classification : Cœur (Core Domain)**

## Description
Ce sous-domaine constitue le cœur stratégique du système **CAR-HMS**. Il encapsule l'ensemble de la logique métier propre au Club de randonnée Cairn :
- **Cycle de vie d'une randonnée :** ouverte (`OPEN`), complète (`FULL`), fermée (`CLOSED`), annulée (`CANCELLED`), terminée (`COMPLETED`). Les inscriptions restantes en liste d'attente à la fermeture passent à `WAITLIST_EXPIRED`.
- **Gestion des inscriptions :** vérification de la compatibilité des niveaux d'habileté (randonnée à son niveau ou au maximum +1 niveau au-dessus), respect de l'adhésion active.
- **Liste d'attente automatisée (FIFO) :** mise en liste d'attente dès que la capacité maximale est atteinte ; repêchage automatique et transparent du premier inscrit en liste d'attente en cas de désistement d'un participant confirmé.
- **Traçabilité des transitions :** auteur et horodatage de la fermeture (`closedBy`, `closedAt`) et de l'annulation (`CancellationInfo`) ; un événement de domaine par changement d'état.

## Éléments clés du modèle
- **Agrégat / Entité racine :** `Hike` (id, titre, description, horaire, capacité, statut, difficulté, id du sentier, id de l'organisateur) ; la liste d'attente est la vue FIFO des inscriptions `WAITLISTED`.
- **Entité :** `Registration` (id, `hikerId`, horodatage, statut : `CONFIRMED`, `WAITLISTED`, `CANCELLED`, `WAITLIST_EXPIRED`).
- **Objets de valeur :** `HikeStatus`, `RegistrationStatus`, `HikeSchedule`, `CancellationInfo`, `RegistrationOutcome`, `SignUpCancellationOutcome`, `HikeSearchCriteria`.
- **Services de domaine :** `HikeCreationPolicy`, `SignUpEligibilityPolicy`.
- **Fabrique / dépôt / façade :** `HikeFactory`, `HikeRepository`, `HikeFacade`.
- **Événements :** voir `events/HikeEvents.kt`.
