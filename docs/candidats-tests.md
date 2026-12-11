# Tests du module Candidats

Compte de test : ADMIN ou AGENT (les deux ont accès complet aux candidats).
Données : `docs/candidats-data-proposition.sql` intégré dans `sql/data.sql`. Le candidat id 1 (Alaoui Youssef, CIN K123456) a un forfait de 10.

## Préparation du scénario « 9 leçons comptabilisées »

À exécuter seulement si le candidat 1 n'a pas déjà 9 leçons comptabilisées :

```sql
SELECT COUNT(*) FROM seance WHERE candidat_id = 1 AND statut IN ('PLANIFIEE', 'TERMINEE');

SET @m = (SELECT MIN(id) FROM moniteur);
INSERT INTO seance (candidat_id, moniteur_id, debut, fin, statut) VALUES
    (1, @m, '2026-10-01 09:00:00', '2026-10-01 10:00:00', 'TERMINEE'),
    (1, @m, '2026-10-02 09:00:00', '2026-10-02 10:00:00', 'TERMINEE'),
    (1, @m, '2026-10-05 09:00:00', '2026-10-05 10:00:00', 'TERMINEE'),
    (1, @m, '2026-10-06 09:00:00', '2026-10-06 10:00:00', 'TERMINEE'),
    (1, @m, '2026-10-07 09:00:00', '2026-10-07 10:00:00', 'TERMINEE'),
    (1, @m, '2026-10-08 09:00:00', '2026-10-08 10:00:00', 'TERMINEE'),
    (1, @m, '2026-10-09 09:00:00', '2026-10-09 10:00:00', 'TERMINEE'),
    (1, @m, '2026-10-12 09:00:00', '2026-10-12 10:00:00', 'TERMINEE'),
    (1, @m, '2026-12-14 09:00:00', '2026-12-14 10:00:00', 'PLANIFIEE'),
    (1, @m, '2026-12-15 09:00:00', '2026-12-15 10:00:00', 'ANNULEE');
```

Contrôle : la requête de décompte doit renvoyer 9.

```sql
SELECT COUNT(*) FROM seance WHERE candidat_id = 1 AND statut IN ('PLANIFIEE', 'TERMINEE');
```

## Tableau des tests

| N° | Scénario | Étapes | Résultat attendu | Résultat obtenu | Capture |
|----|----------|--------|------------------|-----------------|---------|
| 1 | Créer un candidat au forfait 10 | `/app/candidats/nouveau`, remplir tous les champs, forfait 10, Enregistrer | Redirection vers la liste, message « Candidat créé avec succès », candidat visible | | |
| 2 | Afficher puis modifier | Cliquer Modifier sur ce candidat, changer le téléphone, Enregistrer | Message « Candidat modifié avec succès », valeur mise à jour | | |
| 3 | Forfait nul | Créer avec forfait 0 | Erreur « Le forfait doit être d'au moins 1 leçon », champs conservés, rien en base | | |
| 4 | Forfait négatif | Créer avec forfait -3 | Même erreur, champs conservés | | |
| 5 | Forfait non numérique | Saisir « abc » dans le forfait | Erreur « Le forfait doit être un nombre entier », champs conservés | | |
| 6 | Baisse de forfait sous le décompte | Candidat 1 (9 leçons comptabilisées) : forfait 8, Enregistrer | Erreur « Le forfait ne peut pas être inférieur aux 9 leçons déjà comptabilisées », valeur en base inchangée | | |
| 7 | Baisse acceptable | Candidat 1 : forfait 9, Enregistrer | Modification acceptée | | |
| 8 | Décompte avec une séance annulée | Contrôle SQL du décompte (9 comptabilisées + 1 ANNULEE) | Le résultat vaut 9, la séance ANNULEE n'est pas comptée | | |
| 9 | Recherche texte | Saisir « ala » dans la recherche | Seuls les candidats dont nom, prénom ou CIN contient « ala » | | |
| 10 | Recherche par CIN | Saisir « K123 » | Candidat 1 affiché | | |
| 11 | Filtre statut | Choisir INACTIF | Seuls les candidats inactifs (Daoudi, Idrissi) | | |
| 12 | Texte + statut ensemble | Saisir « i » et choisir ACTIF | Résultats vérifiant les deux critères | | |
| 13 | CIN en double | Créer avec le CIN K123456 | Erreur « Ce CIN est déjà utilisé par un autre candidat », champs conservés | | |
| 14 | Champs obligatoires vides | Créer avec nom, prénom et CIN vides | Une erreur lisible sous chaque champ, autres champs conservés | | |
| 15 | Email invalide | Saisir « abc@ » | Erreur « L'adresse email est invalide », champs conservés | | |
| 16 | Suppression d'un candidat lié à une séance | Supprimer le candidat 1, confirmer | Refus avec message « Suppression impossible : ce candidat est lié à des séances. », candidat toujours en liste | | |
| 17 | Suppression confirmée | Supprimer le candidat créé au test 1 (sans séance), confirmer | Message « Candidat supprimé avec succès », candidat disparu | | |
| 18 | Annulation de la confirmation | Cliquer Supprimer puis Annuler dans la boîte de confirmation | Aucune suppression | | |
| 19 | POST/Redirect/GET | Après une création réussie, actualiser la page (F5) | Pas de nouvelle création, pas de renvoi de formulaire | | |
| 20 | Aucune mutation par GET | Ouvrir `/app/candidats/supprimer?id=5` dans le navigateur | Page 404, candidat 5 toujours présent | | |
| 21 | Accès sans session | Se déconnecter, ouvrir `/app/candidats/` | Redirection vers `/connexion` | | |

## Remarques

- Les tests 6, 8 et 16 exigent les séances de la préparation ci-dessus.
- Pour chaque test réussi, joindre une capture dans le rapport (section Candidats).
