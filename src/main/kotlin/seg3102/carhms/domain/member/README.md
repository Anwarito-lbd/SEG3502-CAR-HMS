# Sous-domaine : Gestion des Membres & Certifications (Member & Certification)
**Classification : Support (Supporting Domain)**

## Description
Ce sous-domaine soutient le domaine cœur en fournissant et gérant les informations d'identité métier des adhérents et animateurs du club :
- **Profil des randonneurs :** nom, coordonnées téléphoniques, adresse domiciliaire, date de naissance, personne-ressource en cas d'urgence (nom et téléphone).
- **Adhésion :** code d'invitation initial, statut d'adhésion (`ACTIVE`, `EXPIRED`, `SUSPENDED`).
- **Protection des mineurs :** décharge de responsabilité signée par un tuteur légal (nom obligatoire) si le membre a moins de 18 ans.
- **Niveau d'habileté :** `BEGINNER`, `INTERMEDIATE`, `ADVANCED`, `EXPERT`.
- **Certification des organisateurs :** numéro de certificat de chef de randonnée, dates de délivrance et d'expiration, et niveau d'organisateur maximal autorisé.

## Éléments clés du modèle
- **Agrégat / Entité racine :** `Hiker` (contient `EmergencyContact` et, au plus, une `LeaderCertification`).
- **Agrégat / Entité racine :** `InvitationCode` (cycle de vie indépendant : émis, puis utilisé par un seul randonneur).
- **Entité :** `LeaderCertification`.
- **Objets de valeur :** `SkillLevel` (partagé avec les sous-domaines Randonnées et Sentiers), `MembershipStatus`, `EmergencyContact`, `PersonalInfo`.
- **Service de domaine :** `LiabilityWaiverPolicy`.
- **Fabrique / dépôts / façade :** `HikerFactory`, `HikerRepository`, `InvitationCodeRepository`, `MemberFacade`.
- **Événements :** voir `events/MemberEvents.kt`.
