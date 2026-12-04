# language: fr
Fonctionnalité: Annuler une randonnée (Cancel Hike)
  En tant qu'organisateur de la randonnée ou administrateur
  Je veux annuler une randonnée avant son début en indiquant un motif
  Afin de notifier immédiatement tous les participants et clore l'événement

  Contexte:
    Étant donné une randonnée "Boucle du Roi" programmée le "2026-11-05"
    Et que cette randonnée compte 12 inscrits confirmés et 3 en liste d'attente

  Scénario: Annulation par l'organisateur avec notification des participants
    Quand l'organisateur annule la randonnée avec le motif "Conditions de sentier impraticables (verglas)"
    Alors le statut de la randonnée devient "CANCELLED"
    Et toutes les 15 inscriptions (confirmées et liste d'attente) passent au statut "CANCELLED"
    Et un courriel d'annulation est envoyé aux 15 randonneurs précisant le motif "Conditions de sentier impraticables (verglas)"

  Scénario: Annulation par un administrateur du club
    Quand un administrateur annule la randonnée avec le motif "Fermeture administrative du parc"
    Alors la randonnée est annulée et tous les participants sont notifiés
    Et l'événement de domaine "HikeCancelled" est émis

  Scénario: Refus d'annulation par un randonneur qui n'est ni organisateur ni administrateur
    Quand un randonneur non autorisé tente d'annuler la randonnée avec le motif "Pas disponible"
    Alors le système refuse l'annulation de la randonnée
    Et aucun courriel d'annulation n'est envoyé
