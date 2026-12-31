# Étudiant 2 — Étape 1 : API REST des référentiels

Cette archive est un **complément** au dépôt existant MASI_advanced (commit de base 77f716a, branche feature/etudiant2-API-Rest). Elle contient uniquement des fichiers nouveaux. Ne pas remplacer les fichiers existants de l'étudiant 3.

## Installation

1. Dans le dépôt local MASI_advanced, vérifier la branche :
   ```bash
   git branch --show-current
   git status
   ```
2. Extraire cette archive dans la racine de MASI_advanced (le dossier contenant pom.xml). Fusionner les dossiers src et postman, ne supprimer aucun fichier existant.
3. Démarrer PostgreSQL et vérifier la configuration existante dans src/main/resources/application.properties : base gestion_stages, port PostgreSQL 5432 et port Spring 8089. Utiliser la configuration locale de l'équipe, ne pas ajouter de mot de passe au commit.
4. Depuis la racine du projet (Windows PowerShell) :
   ```powershell
   .\mvnw.cmd "-Dtest=EtudiantControllerTest,EnseignantControllerTest,EntrepriseControllerTest" test
   .\mvnw.cmd spring-boot:run
   ```
   Linux/macOS :
   ```bash
   bash ./mvnw -Dtest=EtudiantControllerTest,EnseignantControllerTest,EntrepriseControllerTest test
   bash ./mvnw spring-boot:run
   ```
   Les tests MockMvc utilisent des services simulés et ne nécessitent pas PostgreSQL. Le démarrage de l'application réelle nécessite la base.
5. Importer postman/GestionStages_Etudiant2_Etape1.postman_collection.json dans Postman. Exécuter chaque dossier dans l'ordre 01 à 07, sur une base de développement uniquement : les tests créent, modifient et suppriment leurs propres données. La collection conserve automatiquement les identifiants créés.

## Routes

| Méthode | Route | Retour |
|---|---|---|
| GET | /api/{ressource} | 200 : liste |
| GET | /api/{ressource}/{id} | 200 : DTO, 404 si absent |
| POST | /api/{ressource} | 201 + Location |
| PUT | /api/{ressource}/{id} | 200 : DTO |
| DELETE | /api/{ressource}/{id} | 204 |

Remplacer {ressource} par etudiants, enseignants ou entreprises. Les modèles de corps de requête sont inclus dans la collection Postman.

Exemple de requête étudiant :

```json
{"nom":"Ben Ali","prenom":"Amine","email":"amine@example.test"}
```

Entreprise : nom, adresse, telephone et email obligatoires. Les réponses excluent les collections de stages pour éviter les références circulaires JSON et ne pas charger inutilement les relations JPA.

Erreurs : 400 (validation, format ou argument métier), 404 (ressource introuvable), 409 (contrainte d'intégrité ou conflit d'état). Les restrictions d'unicité email déjà implémentées dans les services sont conservées; ces services lancent IllegalArgumentException, traitée en 400.

## Architecture

Appel HTTP -> presentation.rest.controllers -> service existant -> repository existant -> JPA/PostgreSQL
- application.dto.request : contrat d'entrée, validation Jakarta.
- application.dto.response : contrat de sortie, indépendant du graphe JPA.
- presentation.rest.exception : format d'erreur commun réservé aux contrôleurs REST.
- entity/FabriqueEntites.java : fabrique de nouvelles entités ; elle utilise les constructeurs protégés depuis le même package. Les entités existantes ne sont pas modifiées.
- Les futurs écrans CSR seront construits avec une coquille Thymeleaf et JavaScript Fetch API (pas de React). Les contrôleurs SSR de l'étudiant 1 restent indépendants. Aucun CORS nécessaire si le tout est servi depuis la même origine.
- Authentification de démonstration uniquement, sans contrôle d'accès réel : ne pas exposer les endpoints publiquement ni utiliser des données réelles.

## Git — après validation locale uniquement

```bash
git status
git add src/main/java/tn/iit/gestionstages/application
git add src/main/java/tn/iit/gestionstages/presentation/rest
git add src/main/java/tn/iit/gestionstages/entity/FabriqueEntites.java
git add src/test/java/tn/iit/gestionstages/presentation/rest
git add postman/GestionStages_Etudiant2_Etape1.postman_collection.json README-ETUDIANT2-STEP1.md
git diff --cached --stat
git commit -m "feat(api): add REST CRUD for students, teachers and companies"
git push -u origin feature/etudiant2-API-Rest
```

Ne pas utiliser git add . si des modifications préexistantes non liées apparaissent dans git status (notamment les fins de ligne Windows). Ne pas merger directement dans develop.

## État des vérifications

- 24 tests MockMvc fournis (8 par contrôleur) ; à exécuter localement.
- Le téléchargement de la distribution Maven du wrapper est bloqué dans l'environnement de travail de l'assistant. Le build et les appels HTTP réels restent à confirmer.
- Les dépendances et versions du pom.xml, la configuration de la base et les fichiers métier d'origine sont laissés intacts.
- Étape suivante : Stage REST, affectations et filtres; ensuite Réunion, Observation, Avancement, Livrable, statistiques et enfin les écrans CSR des trois acteurs.
