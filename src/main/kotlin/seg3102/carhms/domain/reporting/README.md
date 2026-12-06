# Sous-domaine : Rapports & Statistiques (Reporting & Analytics)
**Classification : Support (Supporting Domain)**

## Description
Ce sous-domaine offre aux administrateurs du Club Cairn des outils analytiques sur l'activité des sentiers :
- **Paramètres de requête :** sélection d'un sentier précis et d'une plage temporelle (date de début, date de fin).
- **Indicateurs calculés :** nombre total de randonnées planifiées, nombre total de participants confirmés, nombre de randonnées annulées.
- **Utilité métier :** aide à la prise de décision stratégique pour le conseil d'administration du club (choix des sentiers les plus populaires, ajustement de la programmation selon les saisons, reddition de comptes).

## Éléments clés du modèle
- **Agrégat / Entité racine (modèle de lecture) :** `TrailUsageReport`, calculé à la demande.
- **Objets de valeur :** `DateRange`, `UsageMetrics`, `HikeUsageRecord`.
- **Service de domaine :** `TrailUsageCalculator`.
- **Façade :** `ReportingFacade`.
