# Sous-domaine : Intégration des Sentiers CCN (Trail Integration)
**Classification : Support (Supporting Domain)**

## Description
Ce sous-domaine assure l'interface avec le jeu de données officiel des sentiers publié par la Commission de la capitale nationale (CCN / NCC ArcGIS Hub) :
- **Propriétés des sentiers :** nom, type (sentier, promenade polyvalente), type de surface (gravier, terre, poussière de pierre, asphalte), difficulté (échelle `SkillLevel` : `BEGINNER`, `INTERMEDIATE`, `ADVANCED`, `EXPERT`), saison d'ouverture (`ALL_YEAR`, `SUMMER`, `WINTER`), secteur/zone (Parc de la Gatineau, Ceinture de verdure, Terres urbaines).
- **Infrastructures associées :** disponibilité de stationnement, coordonnées géographiques du point de rassemblement / départ.
- **Règles métier :** le club organise uniquement ses sorties sur les sentiers où la randonnée est officiellement permise par la CCN.
- **Résilience (Qualité) :** cache local garantissant le fonctionnement continu de l'application même en cas d'indisponibilité de l'API externe de la CCN.

## Éléments clés du modèle
- **Agrégat / Entité racine :** `Trail` (copie locale en lecture seule du catalogue CCN, identifiée par son id CCN).
- **Objets de valeur :** `TrailType`, `TrailSurface`, `TrailSeason`, `TrailSector`, `GeoPoint` ; la difficulté est un `SkillLevel` (noyau partagé).
- **Fabrique / dépôt / façade :** `TrailFactory`, `TrailRepository`, `TrailFacade`.
- **Reporté au livrable 3 :** le port d'intégration `NccTrailDataProvider` (aucun cas d'utilisation UC01 à UC09 ne lit l'API de la CCN).
