# MCD — Modèle conceptuel de données

Projet : gestion d'une auto-école (sujet 8 : candidat, moniteur, leçon). Une séance représente une leçon.

## Entités et propriétés

| Entité | Identifiant | Propriétés |
|--------|-------------|------------|
| CANDIDAT | id | nom, prenom, cin, email, telephone, date_inscription, statut, nb_lecons_forfait |
| MONITEUR | id | nom, prenom, email, telephone, actif |
| SEANCE | id | debut, fin, statut, notes |
| UTILISATEUR | id | identifiant, mot_de_passe_hash, role, actif |

## Associations et cardinalités

| Association | Entités | Cardinalités |
|-------------|---------|--------------|
| SUIVRE | CANDIDAT — SEANCE | CANDIDAT (0,N) : un candidat suit zéro ou plusieurs séances. SEANCE (1,1) : une séance concerne exactement un candidat. |
| ANIMER | MONITEUR — SEANCE | MONITEUR (0,N) : un moniteur anime zéro ou plusieurs séances. SEANCE (1,1) : une séance est animée par exactement un moniteur. |

UTILISATEUR n'est lié à aucune autre entité : il sert uniquement à la connexion et aux rôles (ADMIN, AGENT).

## Contraintes de domaine

- CANDIDAT.statut : ACTIF ou INACTIF. CANDIDAT.cin est unique. CANDIDAT.nb_lecons_forfait ≥ 1.
- SEANCE.statut : PLANIFIEE, TERMINEE ou ANNULEE. SEANCE.fin > SEANCE.debut.
- UTILISATEUR.role : ADMIN ou AGENT. UTILISATEUR.identifiant est unique.

## Schéma

```mermaid
erDiagram
    CANDIDAT ||--o{ SEANCE : "SUIVRE"
    MONITEUR ||--o{ SEANCE : "ANIMER"
    UTILISATEUR
```
