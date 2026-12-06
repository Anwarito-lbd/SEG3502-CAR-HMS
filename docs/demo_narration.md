# Narration de la démonstration — Livrable 3

Vidéo muette, 9 min 07 s, 1920×1080. Chaque scène reste affichée quelques secondes après l'action : c'est le moment de finir la phrase. Les pastilles en haut à gauche portent le numéro du cas d'utilisation.

Le lien de la vidéo commentée reste à coller dans `docs/livrable3.md` une fois la voix ajoutée.

| Début | Fin | Pastille |
|---|---|---|
| 0:00 | 0:54 | UC05 Parcourir les randonnées |
| 0:54 | 2:03 | UC06 Enregistrer un randonneur |
| 2:03 | 2:40 | UC11 Se déconnecter |
| 2:40 | 3:39 | UC10 Se connecter · UC03 S'inscrire |
| 3:39 | 4:23 | UC07 Mettre à jour le profil |
| 4:23 | 5:08 | UC04 Annuler une inscription |
| 5:08 | 6:22 | UC01 Créer une randonnée |
| 6:22 | 7:32 | UC08 Annuler une randonnée |
| 7:32 | 8:39 | UC02 Fermer · UC07 Certifier · UC12 Rapport |
| 8:39 | 9:07 | UC09 Rappel sans alerte météo |

## 0:00 — UC05 Parcourir les randonnées

Le catalogue est public. Quatre sorties du club sont ouvertes ou complètes, sans connexion. On filtre par le nom du sentier, « Sentier des Loups ». La fiche montre le départ, la date limite, dix places, la difficulté Avancé, le tracé réel du sentier 62 de la CCN et le point de rencontre choisi à l'avance. Un visiteur ne peut pas s'inscrire : le lien l'amène à la connexion.

## 0:54 — UC06 Enregistrer un randonneur

On crée le compte de Nova avec le code `CAIRN-NOVA-2026`, le courriel `nova@cairn.club` et un mot de passe. La décharge est cochée. Le compte s'ouvre tout de suite, avec le rôle randonneur et le niveau débutant. Dans son catalogue, le sentier des Loups a disparu : la consultation connectée ne propose que les sorties compatibles avec le niveau. En ouvrant quand même la fiche, l'inscription est refusée. La difficulté dépasse la règle : au plus un niveau au-dessus du sien.

## 2:03 — UC11 Se déconnecter

Nova se déconnecte. La session est invalidée. Le catalogue redevient celui du visiteur : Créer, Profil et Administration ne sont plus là, et les quatre randonnées sont de nouveau visibles.

## 2:40 — UC10 Se connecter · UC03 S'inscrire

Léa Morel se connecte, `lea@cairn.club`. Son niveau intermédiaire lui permet le sentier des Loups. Elle s'inscrit. L'inscription est confirmée, il reste neuf places sur dix. Mailpit montre le courriel « Inscription confirmée » envoyé à Léa.

## 3:39 — UC07 Mettre à jour le profil

Léa ouvre son profil et change son téléphone pour 613-555-0199. Le contact d'urgence et l'adresse ne sont visibles que pour elle. L'enregistrement confirme la mise à jour.

## 4:23 — UC04 Annuler une inscription

De retour sur la fiche, Léa annule sa participation tant que la date limite n'est pas passée. Le message confirme l'annulation et la place est de nouveau libre : dix sur dix.

## 5:08 — UC01 Créer une randonnée

Éric Lavoie, organisateur certifié, ouvre Créer. Il choisit le Sentier des Loups, ouvert toute l'année. Le tracé s'affiche. Il saisit le titre « Rendez-vous au cairn des Loups », la description, le 28 décembre à 9 h 30, une durée de 150 minutes, la date limite du 20 décembre à 18 h et une capacité de 8. Il clique sur la carte pour déplacer le point de rencontre, puis enregistre. La fiche reprend le même tracé et l'épingle qu'il vient de poser.

## 6:22 — UC08 Annuler une randonnée

Léa s'inscrit à cette nouvelle sortie. Éric revient sur Mes sorties, indique le motif « Vent trop fort pour le groupe » et annule. Mailpit reçoit le courriel d'annulation adressé à Léa, avec le motif.

## 7:32 — UC02 Fermer · UC07 Certifier · UC12 Rapport

L'administrateur ouvre Administration. La sortie « Clôture : Lauriault au complet » a déjà dépassé sa date limite : Léa est confirmée, Éric est en liste d'attente. Le bouton Fermer la passe à Fermée. Mailpit montre le courriel à Éric : sa demande en liste d'attente a expiré. Le rapport du Sentier des Loups, du 1er au 31 décembre, affiche deux randonnées planifiées, zéro participant encore confirmé et une randonnée annulée. L'administrateur enregistre ensuite la certification CERT-LEA-2026 pour Léa, niveau avancé, valable jusqu'en 2030. Elle apparaît tout de suite sur sa fiche de membre.

## 8:39 — UC09 Rappel sans alerte météo

On simule la panne : l'adresse du service météo devient une adresse injoignable, sans redémarrer l'application. Le rappel de « Belvédère Champlain », qui a lieu demain, est envoyé à la main. L'écran indique que le rappel est parti sans alerte météo. Dans Mailpit, le courriel à Léa donne la date, l'heure, le sentier et le point de rassemblement. Il n'y a ni pluie ni neige. Le planificateur du serveur referait tout seul la fermeture et ce rappel, toutes les cinq minutes ; ici les boutons ont servi à ne pas attendre l'échéance.
