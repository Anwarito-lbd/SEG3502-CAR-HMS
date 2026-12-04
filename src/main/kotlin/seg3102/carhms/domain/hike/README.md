# Sous-domaine : Gestion des Randonnées & Inscriptions (Hike & Registration)
**Classification : Cœur (Core Domain)**

## Description
Ce sous-domaine constitue le cœur stratégique du système **CAR-HMS**. Il encapsule l'ensemble de la logique métier propre au Club de randonnée Cairn :
- **Cycle de vie d'une randonnée :** ouverte (`OPEN`), complète (`FULL`), fermée (`CLOSED`), annulée (`CANCELLED`), terminée (`COMPLETED`).
- **Gestion des inscriptions :** vérification de la compatibilité des niveaux d'habileté (randonnée à son niveau ou au maximum +1 niveau au-dessus), respect de l'adhésion active.
- **Liste d'attente automatisée (FIFO) :** mise en liste d'attente dès que la capacité maximale est atteinte ; repêchage automatique et transparent du premier inscrit en liste d'attente en cas de désistement d'un participant confirmé.
- **Traçabilité des transitions :** enregistrement de l'auteur et de l'horodatage de chaque changement de statut.

## Éléments clés du modèle
- **Agrégat / Entité racine :** `Hike` (identifiant, titre, description, date/heure début, durée, date limite d'inscription, capacité, statut, sentier, organisateur).
- **Entité :** `Registration` (id, randonneurId, horodatage, statut: `CONFIRMED`, `WAITLISTED`, `CANCELLED`).
- **Objets de valeur (Value Objects) :** `HikeStatus`, `RegistrationStatus`, `HikeSchedule`, `Capacity`.
