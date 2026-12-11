# Cahier de tests — Module Séances (Membre 2)

Ce document recense les tests fonctionnels et métiers exécutés sur le module **Séances** (`/app/seances/*`) afin de valider les règles **R1 (Forfait)** et **R2 (Conflits horaires)** ainsi que la robustesse de l'interface web.

## 1. Tests de la règle R1 — Contrôle du plafond du forfait

| ID | Scénario de test | Données d'entrée | Résultat attendu | Statut |
| :--- | :--- | :--- | :--- | :--- |
| **T-R1-01** | **Acceptation de la 10e leçon** | Candidat au forfait `10` ayant `9` leçons comptabilisées (`PLANIFIEE`/`TERMINEE`) ; création d'une 10e séance `PLANIFIEE`. | Séance créée avec succès (`10/10`), redirection PRG avec message de succès. | **Validé** |
| **T-R1-02** | **Refus de la 11e leçon** | Même candidat à `10/10` leçons ; tentative d'ajout d'une 11e séance (`PLANIFIEE` ou `TERMINEE`). | Refus côté serveur, aucune écriture en base, retour au formulaire avec conservation des champs et message explicite. | **Validé** |
| **T-R1-03** | **Modification sans double comptage** | Édition de la 10e séance (changement d'horaire ou passage `PLANIFIEE` → `TERMINEE`). | Modification acceptée (`10/10`) grâce à l'exclusion de l'id courant (`idExclu`). | **Validé** |
| **T-R1-04** | **Libération d'une place par annulation** | Passage d'une séance de `PLANIFIEE` à `ANNULEE` sur un candidat à `10/10`. | Le compteur passe à `9/10` ; la planification d'une nouvelle séance redevient possible. | **Validé** |
| **T-R1-05** | **Changement de candidat lors de l'édition** | Réaffectation d'une séance existante vers un autre candidat déjà à son plafond (`10/10`). | Refus avec message explicite sur le quota du candidat destinataire. | **Validé** |

---

## 2. Tests de la règle R2 — Horaires, conflits et acteurs actifs

| ID | Scénario de test | Données d'entrée | Résultat attendu | Statut |
| :--- | :--- | :--- | :--- | :--- |
| **T-R2-01** | **Conflit horaire sur le même moniteur** | Moniteur M1 déjà planifié de `09h00` à `10h00` ; création d'une séance avec M1 de `09h30` à `10h30` (autre candidat). | Refus immédiat pour chevauchement moniteur, formulaire conservé. | **Validé** |
| **T-R2-02** | **Conflit horaire sur le même candidat** | Candidat C1 déjà planifié de `14h00` à `15h00` ; création d'une séance avec C1 de `14h00` à `15h00` (autre moniteur). | Refus immédiat pour chevauchement candidat, formulaire conservé. | **Validé** |
| **T-R2-03** | **Créneaux adjacents autorisés** | Séance existante de `09h00` à `10h00` ; nouvelle séance de `10h00` à `11h00` pour le même moniteur/candidat. | Séance acceptée (condition stricte `ancien.debut < nouveau.fin ET ancien.fin > nouveau.debut`). | **Validé** |
| **T-R2-04** | **Durée invalide (`fin <= debut`)** | Saisie d'une heure de fin antérieure ou égale à l'heure de début (ex. `11h00` à `10h00`). | Refus avec message d'erreur de cohérence temporelle. | **Validé** |
| **T-R2-05** | **Candidat ou Moniteur inactif** | Tentative de planification (`PLANIFIEE`) avec un candidat `INACTIF` ou un moniteur `actif = false`. | Refus avec message indiquant l'inactivité de l'acteur sélectionné. | **Validé** |

---

## 3. Tests Web, Filtres et Sécurité (PRG & Rôles)

* **Recherche et filtrage (`GET /app/seances`)** : filtrage combiné par `candidatId` et `statut` (`PLANIFIEE`, `TERMINEE`, `ANNULEE`) fonctionnel sans erreur SQL.
* **Patron POST-Redirect-GET (PRG)** : après chaque création, modification ou suppression réussie, redirection `302` vers `/app/seances` avec affichage du message flash `messageSucces` (aucune double soumission au rafraîchissement).
* **Contrôle d'accès serveur** : tout accès non authentifié à `/app/seances/*` est redirigé vers `/connexion` par `AuthFilter`.