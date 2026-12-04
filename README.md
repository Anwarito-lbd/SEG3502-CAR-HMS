# CAR-HMS — Cairn Hiking Management System
## Système de gestion des événements de randonnée du Cairn

**Cours :** SEG 3502 — Conception et architecture de logiciels · Automne 2026  
**Établissement :** Université d'Ottawa (uOttawa)  
**Équipe :** CairnTech (Équipe 12)  
**Membres :**
- Anwar (300254189)
- Manasse (300268472)

---

## 📌 Présentation du Projet (Livrable 1 : Domaine Initial)

Ce dépôt contient la structure initiale du domaine métier (**Domain-Driven Design - DDD**), les interfaces des cas d'utilisation de l'application, les objets de transfert de données (**DTOs** de requête) et l'ensemble des contrats exécutables **BDD Cucumber (Gherkin)** pour le système **CAR-HMS**.

Le projet répond aux exigences initiales formalisées dans le document client **CAR-Req-01**.

---

## 🗂️ Structure du Dépôt

Conformément à la directive du Livrable 1 (Figure 1 de l'énoncé), le code back-end est structuré en **Kotlin** :

```text
seg3102-car-hms/
├── build.gradle.kts
├── settings.gradle.kts
└── src/
    ├── main/
    │   ├── kotlin/seg3102/carhms/
    │   │   ├── CarHmsApplication.kt
    │   │   ├── application/
    │   │   │   ├── dtos/queries/       # DTOs de requête pour chaque commande d'application
    │   │   │   └── usecases/           # Interfaces des 9 cas d'utilisation applicatifs
    │   │   └── domain/                 # Les 6 sous-domaines DDD identifiés
    │   │       ├── hike/               # Cœur : Cycle de vie, Inscriptions & Liste d'attente FIFO (README.md)
    │   │       ├── member/             # Support : Profils, Adhésions & Certifications (README.md)
    │   │       ├── trail/              # Support : Intégration sentiers CCN & Cache local (README.md)
    │   │       ├── identity/           # Générique : Authentification & Sécurité RBAC (README.md)
    │   │       ├── notification/       # Générique : Dispatcher courriels & API météo (README.md)
    │   │       └── reporting/          # Support : Rapports d'achalandage (README.md)
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── kotlin/
        └── resources/seg3102/carhms/contracts/
            ├── browse_hikes.feature        # Contrat UC05
            ├── cancel_hike.feature         # Contrat UC08
            ├── cancel_sign_up.feature      # Contrat UC04
            ├── close_hike.feature          # Contrat UC02
            ├── create_hike.feature         # Contrat UC01
            ├── register_hiker.feature      # Contrat UC06
            ├── send_hike_reminder.feature  # Contrat UC09
            ├── sign_up_for_hike.feature    # Contrat UC03
            └── update_hiker.feature        # Contrat UC07
```

---

---

## 📘 Livrable 2 : Domaine

- Document : [`docs/livrable2.md`](docs/livrable2.md) (modèle du domaine, réalisations des cas d'utilisation, diagrammes Mermaid).
- Domaine : `src/main/kotlin/seg3102/carhms/domain/<sous-domaine>/{entities,valueobjects,events,factories,repositories,services,facade}`.
- Cas d'utilisation : `src/main/kotlin/seg3102/carhms/application/usecases/implementation`.
- Services d'application : `src/main/kotlin/seg3102/carhms/application/services` (`EmailService`, `WeatherService`, `DomainEventEmitter`).
- Contrats exécutables : `src/test/resources/seg3102/carhms/contracts/*.feature`, étapes dans `src/test/kotlin/seg3102/carhms/contracts/steps`, stubs dans `src/test/kotlin/seg3102/carhms/stubs`.
- Intégration continue (bonus) : `.github/workflows/contrats.yml`, déclenchement manuel depuis l'onglet Actions.

```bash
./gradlew test   # exécute les 28 scénarios Cucumber
```

---

## 🚀 Commandes de Construction & Vérification

Le projet utilise **Gradle** avec le wrapper inclus :

```bash
# Vérifier la compilation et exécuter les tests
./gradlew test

# Construire le projet complet
./gradlew build
```

---

## 🌿 Branches Git

- `main` : branche principale (livrables 1 et 2).
