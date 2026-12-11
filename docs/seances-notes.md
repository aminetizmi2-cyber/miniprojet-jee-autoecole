# Documentation technique — Module Séances (Membre 2)

## 1. Périmètre et architecture MVC
Le module **Séances** permet la gestion complète (CRUD) des leçons de conduite reliant un **Candidat** et un **Moniteur** selon l'architecture MVC/JEE imposée (Jakarta Servlet/JSP, JDBC pur via `DataSource` JNDI `java:comp/env/jdbc/AutoEcoleDB`).

* **Modèle** : `ma.estk.autoecole.modele.Seance` (`id`, `candidatId`, `moniteurId`, `debut`, `fin`, `statut`, `notes`).
* **Accès aux données (DAO)** : `SeanceDao` / `JdbcSeanceDao` utilisant exclusivement des `PreparedStatement` avec `try-with-resources`.
* **Couche Métier (Service)** : `SeanceService` / `SeanceServiceImpl` centralisant toutes les règles de validation et de gestion.
* **Contrôleur Web** : `SeanceServlet` mappé sur `/app/seances/*` appliquant le patron **POST-Redirect-GET (PRG)** et la conservation des saisies en cas d'erreur.
* **Vues JSP** : `WEB-INF/vues/seances/liste.jsp` (recherche par candidat, filtre par statut, suppression confirmée) et `WEB-INF/vues/seances/formulaire.jsp`.

---

## 2. Routes HTTP et contrôle d'accès
Conformément au contrat technique v2 :
* `GET /app/seances` : affichage de la liste filtrée des séances.
* `GET /app/seances/nouveau` : formulaire de planification d'une nouvelle séance.
* `GET /app/seances/modifier?id=...` : formulaire d'édition d'une séance existante.
* `POST /app/seances/creer` : validation métier et insertion en base.
* `POST /app/seances/modifier` : validation métier et mise à jour en base.
* `POST /app/seances/supprimer` : suppression sécurisée (aucune mutation par `GET`).

Les rôles `ADMIN` et `AGENT` ont accès à la gestion des séances après authentification vérifiée côté serveur par `AuthFilter`.

---

## 3. Règles métier implémentées côté serveur

### R1 — Contrôle du plafond du forfait (Règle obligatoire)
Un candidat ne peut pas dépasser le quota de leçons défini dans `candidat.nb_lecons_forfait` :
1. **Statuts comptabilisés** : seules les séances ayant le statut `PLANIFIEE` ou `TERMINEE` consomment une leçon. Le statut `ANNULEE` libère automatiquement une place.
2. **Calcul dynamique** : lors de la création ou de la modification d'une séance, le service interroge `candidatDao.compterLeconsComptabilisees(candidatId, idExclu)` en excluant l'identifiant de la séance en cours d'édition (`idExclu`), puis ajoute `1` si le nouveau statut est `PLANIFIEE` ou `TERMINEE`.
3. **Refus propre** : si le total calculé dépasse `nbLeconsForfait`, l'opération est bloquée avant toute écriture SQL, un message explicite est affiché et les données saisies dans le formulaire sont conservées.

### R2 — Prévention des conflits horaires et intégrité (Règle supplémentaire)
1. **Cohérence temporelle** : vérification stricte que `fin > debut` (durée positive).
2. **Activation des acteurs** : lors de la planification (`PLANIFIEE`), le candidat doit avoir le statut `ACTIF` et le moniteur doit avoir `actif = true`.
3. **Non-chevauchement (`Overlap`)** : deux séances `PLANIFIEE` ne peuvent pas se chevaucher pour le même moniteur ou le même candidat selon la condition mathématique :
   $$\text{ancien.debut} < \text{nouveau.fin} \quad \text{ET} \quad \text{ancien.fin} > \text{nouveau.debut}$$
   * Les créneaux adjacents (ex. `09h00–10h00` suivi de `10h00–11h00`) sont autorisés.
   * En mode modification, la séance courante (`idExclu`) est exclue de la recherche de conflit.