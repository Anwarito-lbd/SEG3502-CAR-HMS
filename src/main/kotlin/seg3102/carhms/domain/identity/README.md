# Sous-domaine : Authentification & Sécurité (Identity & Security)
**Classification : Générique (Generic Subdomain)**

## Description
Ce sous-domaine gère la sécurité, l'identification et le contrôle d'accès conforme au modèle RBAC (Role-Based Access Control) :
- **Identifiants :** courriel unique, mot de passe haché de manière sécurisée (BCrypt/Argon2).
- **Rôles applicatifs :**
  - Le visiteur anonyme (consultation libre des randonnées ouvertes) n'a pas de compte et donc pas de rôle.
  - `HIKER` : inscription, gestion du profil, annulation de ses inscriptions.
  - `ORGANIZER` : création et gestion de ses randonnées.
  - `ADMINISTRATOR` : gestion des utilisateurs, approbation des organisateurs, annulation globale, génération des rapports d'audit.
- **Autorisation fine :** restriction stricte des points d'entrée d'API et des commandes d'application selon les privilèges de l'utilisateur connecté.

## Éléments clés du modèle
- **Agrégat / Entité racine :** `UserAccount` (courriel, mot de passe haché, au moins un rôle ; l'id est celui du `Hiker` pour un membre).
- **Objets de valeur :** `Role` (`HIKER`, `ORGANIZER`, `ADMINISTRATOR`), `PasswordHash`.
- **Fabrique / dépôt / façade :** `UserAccountFactory`, `UserAccountRepository`, `IdentityFacade`.
- **Reporté au livrable 3 :** sessions et jetons d'authentification (Spring Security).
