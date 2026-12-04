# Sous-domaine : Authentification & Sécurité (Identity & Security)
**Classification : Générique (Generic Subdomain)**

## Description
Ce sous-domaine gère la sécurité, l'identification et le contrôle d'accès conforme au modèle RBAC (Role-Based Access Control) :
- **Gestion des sessions et identifiants :** courriel unique, mot de passe haché de manière sécurisée (BCrypt/Argon2).
- **Rôles applicatifs :**
  - `VISITOR` : consultation libre des randonnées ouvertes.
  - `HIKER` : inscription, gestion du profil, annulation de ses inscriptions.
  - `ORGANIZER` : création et gestion de ses randonnées.
  - `ADMINISTRATOR` : gestion des utilisateurs, approbation des organisateurs, annulation globale, génération des rapports d'audit.
- **Autorisation fine :** restriction stricte des points d'entrée d'API et des commandes d'application selon les privilèges de l'utilisateur connecté.

## Éléments clés du modèle
- **Entité :** `UserAccount`
- **Objets de valeur :** `UserRole`, `HashedPassword`, `AuthToken`.
