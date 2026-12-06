# Sous-domaine : Notifications & Météo (Notification & Weather)
**Classification : Générique (Generic Subdomain)**

## Description
Ce sous-domaine prend en charge les communications asynchrones et l'intégration des prévisions météorologiques tierces :
- **Rappels automatiques (J-1) :** envoi d'un courriel récapitulatif 24h avant la tenue d'une randonnée à chaque participant confirmé (date, heure, sentier, point de départ).
- **Avertissements météo :** interrogation du service météorologique externe pour le point de départ du sentier. Si de la pluie ou de la neige est prévue, un encadré d'avertissement est injecté dans le courriel.
- **Tolérance aux pannes :** si le service météo est inaccessible, le rappel est expédié normalement sans bloquer l'envoi.
- **Courriels d'événements :** confirmation d'inscription, avis de placement en liste d'attente, avis de promotion de la liste d'attente vers place confirmée, avis d'annulation de randonnée avec motif.

## Éléments clés du modèle
- **Aucun agrégat :** rien n'est conservé ; les courriels sont calculés puis envoyés.
- **Objets de valeur :** `EmailMessage`, `ReminderDetails`, `WeatherForecast`, `WeatherCondition`.
- **Service de domaine :** `MessageComposer`.
- **Façade :** `NotificationFacade`.
- **Services extérieurs (interfaces du paquetage `application.services`) :** `EmailService`, `WeatherService` (lève `WeatherServiceUnavailableException` en cas de panne).
