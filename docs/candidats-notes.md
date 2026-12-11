# Partie Candidats (Membre 1)

Auteur : Zouhair. Branche : `feature/zouhair-candidats`.

## 1. Objectif

Gérer les candidats de l'auto-école et leur forfait de leçons, fournir au module Séances le décompte des leçons comptabilisées de chaque candidat, et réunir les schémas Merise du groupe.

## 2. Fichiers du module

| Couche | Fichier |
|--------|---------|
| Modèle | `modele/Candidat.java` |
| DAO | `dao/CandidatDao.java`, `dao/jdbc/JdbcCandidatDao.java` |
| Service | `service/CandidatService.java`, `service/impl/CandidatServiceImpl.java` |
| Web | `web/CandidatServlet.java` |
| Vues | `WEB-INF/vues/candidats/liste.jsp`, `WEB-INF/vues/candidats/formulaire.jsp` |
| Documentation | `docs/candidats-notes.md`, `docs/candidats-tests.md`, `docs/candidats-data-proposition.sql`, `docs/merise/` |

Le SQL se trouve uniquement dans le DAO, les validations et règles uniquement dans le service, et la servlet ne gère que le protocole HTTP.

## 3. Routes

| Méthode | Route | Action |
|---------|-------|--------|
| GET | `/app/candidats/` | liste avec recherche (`q`) et filtre (`statut`) |
| GET | `/app/candidats/nouveau` | formulaire de création |
| GET | `/app/candidats/modifier?id=` | formulaire de modification |
| POST | `/app/candidats/creer` | création |
| POST | `/app/candidats/modifier` | modification |
| POST | `/app/candidats/supprimer` | suppression |

Aucune modification de données n'est faite par GET. Après un POST réussi, la servlet redirige vers la liste (POST/Redirect/GET) et place le message dans l'attribut de session `messageSucces`. Les deux rôles, ADMIN et AGENT, ont accès complet ; l'accès sans session est refusé par `AuthFilter`.

## 4. Validations (service)

- Nom, prénom et CIN obligatoires ; longueurs maximales 100, 100 et 20 caractères.
- Email facultatif, mais de forme valide s'il est saisi.
- Statut ACTIF ou INACTIF ; forfait entier supérieur ou égal à 1.
- Les champs sont nettoyés (espaces retirés, CIN en majuscules, valeurs vides converties en absence de valeur).
- CIN unique : le doublon est détecté par la contrainte UNIQUE de MySQL et signalé par une erreur lisible.
- Baisse de forfait refusée si elle descend sous le nombre de leçons déjà comptabilisées.
- Suppression refusée si le candidat est lié à des séances (clé étrangère en RESTRICT), sans perte de données.

En cas d'erreur, la servlet réaffiche le formulaire avec les valeurs saisies et un message sous chaque champ fautif.

## 5. Décompte partagé avec les Séances

`CandidatDao.compterLeconsComptabilisees(candidatId, idExclu)` est écrit une seule fois et réutilisé par le service des séances. Une séance PLANIFIEE ou TERMINEE compte pour une leçon, une séance ANNULEE ne compte pas :

```sql
SELECT COUNT(*) FROM seance
WHERE candidat_id = ? AND statut IN ('PLANIFIEE', 'TERMINEE')
  AND id <> ?
```

La condition `id <> ?` n'est ajoutée que si `idExclu` est fourni (modification d'une séance). Il vaut null en création et pour vérifier une baisse de forfait.

## 6. Gestion des erreurs

Le DAO traduit deux erreurs MySQL en exceptions propres : le code 1062 (doublon) devient `CinDejaUtiliseException` et le code 1451 (clé étrangère) devient `CandidatLieException`. Le service les convertit en `ValidationException`, qui contient les messages par champ affichés dans les pages. Les autres erreurs SQL deviennent une `ServiceException` et aboutissent à la page 500, sans afficher de trace dans les JSP.

## 7. Tests

Le plan de tests (21 scénarios) et le script de préparation du cas « forfait 10 avec 9 leçons comptabilisées » sont dans `docs/candidats-tests.md`. Les résultats obtenus et les captures sont à compléter après exécution sur Tomcat.

## 8. Difficultés et choix

- Les trois modules partagent des signatures : le contrat v2 a permis de publier tôt `CandidatDao` pour que le module Séances puisse s'appuyer dessus.
- Pour que le service ne dépende pas des codes d'erreur de MySQL, la traduction est faite dans le DAO.
- JSTL n'était pas présent au départ dans le `pom.xml` : Amine l'a ajouté.
- La feuille `app.css` commune ne contenait pas de styles pour les tableaux et les formulaires : les pages Candidats utilisent un petit bloc de styles local, préfixé `cand-`, qu'il sera facile de remplacer.

## 9. Captures à insérer dans le rapport

- Liste des candidats avec recherche et filtre.
- Formulaire de création avec erreurs (CIN en double, forfait nul).
- Refus de la baisse de forfait à 8 avec 9 leçons comptabilisées.
- Refus de suppression d'un candidat lié à une séance.
- Message de succès après création.
