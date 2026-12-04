# language: fr
Fonctionnalité: Fermer une randonnée (Close Hike)
  En tant que système automatisé ou administrateur
  Je veux fermer les inscriptions d'une randonnée dès que sa date limite est atteinte
  Afin de figer la liste finale des participants pour l'organisation

  Scénario: Fermeture automatique à la date limite d'inscription
    Étant donné une randonnée avec la date limite d'inscription "2026-10-18T18:00:00"
    Quand l'heure système atteint "2026-10-18T18:00:01"
    Alors le statut de la randonnée bascule à "CLOSED"
    Et aucune nouvelle inscription n'est autorisée
    Et aucune annulation d'inscription n'est plus acceptée
    Et l'événement de domaine "HikeClosed" est émis

  Scénario: Expiration de la liste d'attente à la fermeture
    Étant donné une randonnée complète avec 2 randonneurs en liste d'attente et la date limite "2026-10-18T18:00:00"
    Quand l'heure système atteint "2026-10-18T18:00:01"
    Alors le statut de la randonnée bascule à "CLOSED"
    Et les 2 inscriptions en liste d'attente passent au statut "WAITLIST_EXPIRED"
    Et les 2 randonneurs en liste d'attente sont avisés par courriel
