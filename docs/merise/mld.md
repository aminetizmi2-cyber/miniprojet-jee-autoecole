# MLD — Modèle logique de données

Notation : la clé primaire est en gras, les clés étrangères sont précédées de `#`.

```
utilisateur (**id**, identifiant, mot_de_passe_hash, role, actif)

candidat (**id**, nom, prenom, cin, email, telephone, date_inscription, statut, nb_lecons_forfait)

moniteur (**id**, nom, prenom, email, telephone, actif)

seance (**id**, #candidat_id, #moniteur_id, debut, fin, statut, notes)
```

## Clés étrangères

| Table | Colonne | Référence | Suppression |
|-------|---------|-----------|-------------|
| seance | candidat_id | candidat(id) | RESTRICT |
| seance | moniteur_id | moniteur(id) | RESTRICT |

## Contraintes

| Table | Contrainte |
|-------|------------|
| utilisateur | identifiant UNIQUE ; role IN ('ADMIN', 'AGENT') |
| candidat | cin UNIQUE ; statut IN ('ACTIF', 'INACTIF') ; nb_lecons_forfait ≥ 1 |
| seance | statut IN ('PLANIFIEE', 'TERMINEE', 'ANNULEE') ; fin > debut |

## Passage du MCD au MLD

Chaque entité devient une table. Les associations SUIVRE et ANIMER ont une cardinalité (1,1) du côté SEANCE : elles ne créent pas de table, la clé de CANDIDAT et celle de MONITEUR migrent dans SEANCE comme clés étrangères.
