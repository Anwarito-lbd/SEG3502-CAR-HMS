# CAR-HMS — Cairn Hiking Management System

Système de gestion des événements de randonnée du Club Cairn.  
**Cours :** SEG 3502 — Université d'Ottawa · **Équipe :** CairnTech (Équipe 12)

Livrable 3 : application complète (Angular, Spring Boot, PostgreSQL). Les documents des livrables précédents restent dans `docs/livrable2.md` et le rapport du livrable 1. Ce livrable est décrit dans `docs/livrable3.md`.

## Lancer l'application

Prérequis : Docker avec Compose v2.

```bash
docker compose up --build
```

Puis ouvrir :

| Service | Adresse |
|---|---|
| Application (interface) | http://localhost:8080 |
| API (accès direct) | http://localhost:8081 |
| Courriels capturés (Mailpit) | http://localhost:8025 |
| PostgreSQL | `localhost:5432`, base et compte `carhms` |

Le backend joint PostgreSQL et Mailpit par `host.docker.internal` (les ports publiés sur la machine). L'interface proxifie `/api` de la même façon. Ce chemin fonctionne avec Docker Desktop et avec un pont Docker qui ne relaie pas le trafic d'un conteneur à l'autre.

La page web sert l'interface et proxifie `/api` vers le backend. Les heures saisies dans les formulaires sont les heures du club (`America/Toronto`), sans conversion de fuseau.

Arrêt : `docker compose down`. Les données PostgreSQL restent dans le volume `carhms-pg`.

### Sans Docker (développement)

1. PostgreSQL local, base `carhms`, utilisateur et mot de passe `carhms`.
2. Mailpit (ou un SMTP) sur le port 1025 si les courriels doivent partir.
3. `./gradlew bootRun` (API sur le port 8080 ; ajuster alors `frontend/proxy.conf.json`).
4. Dans `frontend/` : `npm ci` puis `npm start` (http://localhost:4200, le proxy vise le port 8081 par défaut).

Tests des contrats : `./gradlew test`.  
Build de l'interface : `cd frontend && npm ci && npm run build`.

## Comptes de démonstration

| Rôle | Courriel | Mot de passe |
|---|---|---|
| Administrateur | `admin@cairn.club` | `CairnAdmin#12` |
| Organisateur (Éric Lavoie, niveau avancé) | `eric@cairn.club` | `Organisateur#12` |
| Randonneur (Léa Morel, niveau intermédiaire) | `lea@cairn.club` | `Randonneur#12` |

## Codes d'invitation

Chaque code est à usage unique et n'est valable que pour le courriel indiqué.

| Code | Courriel attendu |
|---|---|
| `CAIRN-NOVA-2026` | `nova@cairn.club` |
| `CAIRN-SAM-2026` | `sam@cairn.club` |
| `CAIRN-MINEUR-2026` | `mineur@cairn.club` |

Pour le mineur, la date de naissance doit avoir moins de 18 ans et le nom du tuteur légal est obligatoire.

## Fermer une randonnée et envoyer les rappels

Les deux actions sont exécutées par un planificateur dans le backend (délai initial de 5 minutes, puis toutes les 5 minutes). Pour la démonstration, ne pas attendre : le compte administrateur a des boutons, et les mêmes actions existent en HTTP.

Dans **Administration** :

- **Fermer les randonnées échues** — toutes les sorties OPEN ou FULL dont la date limite est passée. La sortie semée « Clôture : Lauriault au complet » est dans ce cas : Léa est confirmée, Éric est en liste d'attente (le courriel d'expiration part vers Mailpit).
- **Envoyer les rappels J-1** — les sorties de demain qui n'ont pas encore reçu leur rappel. « Rappel : belvédère Champlain » est semée pour demain, avec Léa confirmée.
- Sur chaque ligne, **Fermer** et **Rappel** visent une seule randonnée. Le rappel unitaire échoue si la sortie n'est pas demain : c'est la règle du domaine.

Équivalents HTTP (session administrateur) :

```bash
curl -c cookies.txt -H 'Content-Type: application/json' \
  -d '{"email":"admin@cairn.club","password":"CairnAdmin#12"}' \
  http://localhost:8080/api/auth/login

curl -b cookies.txt -X POST http://localhost:8080/api/admin/maintenance/close-due
curl -b cookies.txt -X POST http://localhost:8080/api/admin/maintenance/send-reminders
```

Pour rapprocher le planificateur pendant une démo :  
`CARHMS_SCHEDULER_DELAY_MS=15000` et `CARHMS_SCHEDULER_INITIAL_DELAY_MS=15000`, puis redémarrer le backend.

## Panne du service météo

L'adresse est `CARHMS_WEATHER_BASE_URL` (défaut : Open-Meteo). L'administrateur peut la changer sans redémarrage :

- bouton **Simuler une panne** (pointe vers `http://127.0.0.1:9/forecast`) ;
- bouton **Rétablir Open-Meteo** ;
- ou `PUT /api/admin/weather` avec `{"baseUrl":"http://127.0.0.1:9/forecast"}`.

Relancer ensuite le rappel J-1. Le courriel part quand même, sans alerte météo. Le remettre sur Open-Meteo et renvoyer n'est possible qu'une fois : le domaine n'envoie le rappel qu'une seule fois. Pour rejouer la scène, recréer les volumes (`docker compose down -v && docker compose up --build`) afin de régénérer la sortie de demain.

## Scénario de démonstration (environ 10 minutes)

1. **Visiteur** — http://localhost:8080, catalogue, filtres, carte du sentier et point de rencontre. Montrer qu'une action d'inscription renvoie à la connexion.
2. **Inscription** — code `CAIRN-NOVA-2026`, courriel `nova@cairn.club`, niveau Débutant. La session s'ouvre.
3. **Refus de niveau** — Nova ouvre « Couleurs d'automne sur le sentier des Loups » (avancé) et tente de s'inscrire. Le domaine refuse.
4. **Déconnexion** — Nova redevient visiteur.
5. **Connexion Léa** — elle s'inscrit à la sortie des Loups (confirmée). Montrer le courriel dans Mailpit et la carte.
6. **Profil** — Léa change son téléphone.
7. **Annulation d'inscription** — Léa annule, la place se libère.
8. **Connexion Éric** — il crée une randonnée sur un sentier ouvert toute l'année, clique le point de rencontre sur la carte, puis la fiche affiche le tracé et le point.
9. **Annulation de sortie** — Éric annule cette nouvelle sortie avec un motif. Mailpit reçoit l'avis s'il y avait des inscrits ; sinon montrer l'annulation sur « Mes sorties » après avoir fait inscrire Léa.
10. **Administration** — `admin@cairn.club`. Fermer « Clôture : Lauriault au complet » (courriel d'attente expirée à Éric). Rapport d'utilisation sur le sentier des Loups, période couvrant les sorties semées. Changer l'adhésion ou enregistrer une certification.
11. **Météo en panne** — Simuler une panne, envoyer le rappel de « Belvédère Champlain ». Le courriel part sans alerte. Dire que le planificateur referait ces deux actions tout seul.
12. **Carte** — revenir sur le catalogue et la fiche : tracé CCN et point de rencontre choisi à l'étape 8, s'il n'a pas été annulé ; sinon la sortie des Loups semée a déjà un point décalé du départ officiel.

## Données des sentiers

Réplique de la couche publique NCC *Paths and Trails* (parc de la Gatineau), fichier `src/main/resources/ncc/gatineau-trails.geojson`.  
Source : https://services2.arcgis.com/WLyMuW006nKOfa5Z/arcgis/rest/services/NCC_Paths_and_Trails/FeatureServer/1
