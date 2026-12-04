# language: fr
Fonctionnalité: Mettre à jour un randonneur (Update Hiker)
  En tant que randonneur ou administrateur du club
  Je veux mettre à jour les informations du profil, le statut d'adhésion ou enregistrer une certification
  Afin de maintenir les dossiers à jour et habiliter les organisateurs

  Scénario: Mise à jour de ses propres coordonnées par un randonneur
    Étant donné un randonneur connecté "Michel Tremblay"
    Quand Michel met à jour son numéro de téléphone vers "613-555-9988" et son contact d'urgence
    Alors les nouvelles informations sont enregistrées dans son profil
    Et l'événement de domaine "HikerProfileUpdated" est émis

  Scénario: Enregistrement d'une certification de chef de randonnée par un administrateur
    Étant donné un administrateur connecté
    Et un randonneur "Julie"
    Quand l'administrateur enregistre la certification suivante pour Julie :
      | numeroCertificat    | CERT-2026-042 |
      | dateDelivrance      | 2026-09-01    |
      | dateExpiration      | 2027-09-01    |
      | niveauOrganisateur  | ADVANCED      |
    Alors Julie devient reconnue comme organisatrice de randonnée
    Et Julie est habilitée à organiser des randonnées de difficulté jusqu'à "ADVANCED"
    Et l'événement de domaine "LeaderCertificationRegistered" est émis

  Scénario: Suspension d'une adhésion par un administrateur
    Étant donné un administrateur connecté
    Et un randonneur avec une adhésion "ACTIVE"
    Quand l'administrateur modifie le statut d'adhésion vers "SUSPENDED"
    Alors le statut du randonneur devient "SUSPENDED"
    Et ce randonneur ne peut plus s'inscrire à de nouvelles randonnées
    Et l'événement de domaine "MembershipStatusChanged" est émis
