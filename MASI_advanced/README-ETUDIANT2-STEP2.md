# Étudiant 2 — Étape 2 : API REST des stages

## Installation et intégration

Pré-requis : Étape 1 installée et validée, branche feature/etudiant2-API-Rest, Docker opérationnel.
Extraire cette archive dans la racine du dépôt MASI_advanced (où se trouve pom.xml).

L'archive ajoute uniquement 8 fichiers. Elle ne remplace aucun fichier de l'étape 1 ni aucune classe, configuration ou service de l'étudiant 3. Conserver compose.yaml et application.properties déjà fonctionnels.

Dans la même session PowerShell où POSTGRES_PASSWORD est défini :
```powershell
docker compose up -d --build backend
docker compose logs --tail=40 backend
```

Si la variable POSTGRES_PASSWORD n'est plus disponible, la redéfinir avec le **même** mot de passe que celui du volume Docker existant (pas un nouveau mot de passe). Ne pas supprimer le volume.
Attendre "Started GestionStagesApplication" avant les tests.

Tests automatisés facultatifs, si Maven est disponible localement :
```powershell
.\mvnw.cmd "-Dtest=StageControllerTest" test
```
16 tests MockMvc utilisant les vraies méthodes métier et des repositories simulés. Ils ne nécessitent pas de PostgreSQL. Le build Maven n'a pas été exécuté par l'assistant : dépendances indisponibles dans son environnement.

## Contrat de l'API

Base : http://localhost:8089/api/stages

| Méthode | URL | Résultat |
| --- | --- | --- |
| GET | /api/stages | 200, liste |
| GET | /api/stages?etudiantId=1 | 200, stages de cet étudiant |
| GET | /api/stages?enseignantId=2 | 200, stages encadrés |
| GET | /api/stages?entrepriseId=4 | 200, stages dans cette entreprise |
| GET | /api/stages?statut=EN_COURS | 200, stages filtrés |
| GET | /api/stages/10 | 200, un stage ou 404 |
| POST | /api/stages | 201 + Location |
| PUT | /api/stages/10 | 200, modification complète |
| PATCH | /api/stages/10/enseignant | 200, affectation ciblée |
| DELETE | /api/stages/10 | 204 |

Les quatre paramètres de GET sont facultatifs et cumulables (ET). Un filtre sans résultat produit une liste vide. Les filtres actuels utilisent la liste du service existant, en mémoire (suffisant pour le mini-projet, à optimiser en SQL/JPA si le volume augmente).

StatutStage : PLANIFIE, EN_COURS, TERMINE, ANNULE.
Dates : AAAA-MM-JJ. La date de fin doit être strictement postérieure à la date de début.
Un étudiant ne peut avoir qu'un stage EN_COURS. Le service métier existant assure ces règles.

## Scénario Postman manuel (aucune collection à importer)

Pour POST, PUT et PATCH : Body > raw > JSON. Les exemples ci-dessous utilisent des identifiants d'exemple, à remplacer impérativement par les identifiants réellement retournés par les POST dans votre base. Tester uniquement des données de développement.

### A. Préparer les références (si les données précédentes ont été supprimées)

1. POST /api/etudiants, 201 :
```json
{"nom":"Ben Ali","prenom":"Amine","email":"amine.stage.test@example.com"}
```
Noter E = id retourné.

2. POST /api/enseignants, 201 :
```json
{"nom":"Trabelsi","prenom":"Mohamed","email":"mohamed.stage.test@example.com"}
```
Noter T1 = id retourné.

3. POST /api/enseignants, 201 :
```json
{"nom":"Mansour","prenom":"Sarra","email":"sarra.stage.test@example.com"}
```
Noter T2 = id retourné.

4. POST /api/entreprises, 201 :
```json
{"nom":"Tech Stage Test","adresse":"Sfax","telephone":"74234567","email":"entreprise.stage.test@example.com"}
```
Noter C = id retourné. Utiliser des emails différents si déjà présents.

### B. Tester les stages

1. POST /api/stages — 201 Created :
```json
{
  "sujet": "Application de gestion des stages",
  "description": "Développement d'une interface REST et CSR",
  "anneeUniversitaire": "2026-2027",
  "dateDebut": "2027-02-01",
  "dateFin": "2027-06-30",
  "statut": "EN_COURS",
  "etudiantId": 1,
  "enseignantId": 2,
  "entrepriseId": 4
}
```
Remplacer 1, 2, 4 respectivement par E, T1, C. Noter S = id du stage créé.
La réponse contient les objets DTO etudiant, enseignant, entreprise (sans collections JPA).

2. GET /api/stages — 200, le nouveau stage est présent.
3. GET /api/stages/S — 200, vérifier sujet, statut et les identifiants de relations.
4. GET /api/stages?etudiantId=E — 200, S présent.
5. GET /api/stages?enseignantId=T1 — 200, S présent.
6. GET /api/stages?entrepriseId=C — 200, S présent.
7. GET /api/stages?statut=EN_COURS — 200, S présent.
8. GET /api/stages?etudiantId=E&enseignantId=T1&statut=EN_COURS — 200, S présent.

9. POST /api/stages avec le même corps que B1 — 409 Conflict (second stage EN_COURS).
10. POST /api/stages avec le corps B1 sauf dateFin = "2027-01-01" — 400 Bad Request.
11. POST /api/stages avec corps {} — 400 Bad Request et fieldErrors.
12. POST /api/stages avec corps B1 sauf entrepriseId = un identifiant inexistant — 404 Not Found.
13. GET /api/stages?statut=INVALID — 400 Bad Request.

14. PUT /api/stages/S — 200 :
```json
{
  "sujet": "Application de gestion des stages - Version 2",
  "description": "Développement REST, CSR et tests",
  "anneeUniversitaire": "2026-2027",
  "dateDebut": "2027-02-01",
  "dateFin": "2027-07-15",
  "statut": "EN_COURS",
  "etudiantId": 1,
  "enseignantId": 2,
  "entrepriseId": 4
}
```
Remplacer 1, 2, 4 par E, T1, C.

15. PATCH /api/stages/S/enseignant — 200 :
```json
{"enseignantId":3}
```
Remplacer 3 par T2. Vérifier enseignant.id = T2 et que le sujet, le statut, les dates, l'étudiant et l'entreprise restent inchangés.
16. GET /api/stages?enseignantId=T2 — 200, S présent.
17. GET /api/stages?enseignantId=T1 — 200, S absent.
18. PATCH /api/stages/S/enseignant avec {"enseignantId":999999999} (si cet identifiant n'existe pas) — 404.
19. PATCH /api/stages/S/enseignant avec {} — 400.
20. DELETE /api/stages/S — 204 No Content.
21. GET /api/stages/S — 404 Not Found.

Conserver les références E, T1, T2 et C pour les prochaines étapes. Il faudra créer un autre stage pour les réunions, observations, avancements et livrables. Ne jamais supprimer les données des coéquipiers.

## Architecture et Git

StageController -> StageApiService (adaptateur DTO) -> StageService et services de références -> repositories existants -> PostgreSQL.
FabriqueStages est une nouvelle classe permettant l'utilisation du constructeur JPA protégé de Stage sans modifier l'entité.
Aucune transformation de l'architecture, aucun changement de base, aucune authentification réelle.

Après validation :
```bash
git add src/main/java/tn/iit/gestionstages/application/dto/request/StageRequest.java
git add src/main/java/tn/iit/gestionstages/application/dto/request/AffectationEnseignantRequest.java
git add src/main/java/tn/iit/gestionstages/application/dto/response/StageResponse.java
git add src/main/java/tn/iit/gestionstages/application/service/StageApiService.java
git add src/main/java/tn/iit/gestionstages/entity/FabriqueStages.java
git add src/main/java/tn/iit/gestionstages/presentation/rest/controllers/StageController.java
git add src/test/java/tn/iit/gestionstages/presentation/rest/StageControllerTest.java
git add README-ETUDIANT2-STEP2.md
git diff --cached --stat
git commit -m "feat(api): add internship CRUD, filters and supervisor assignment"
```

Ne jamais committer .env ou des mots de passe. La configuration Docker provient de develop : ne la dupliquer pas dans un commit étudiant 2 ; synchroniser la branche avec develop avant la PR, en préservant le travail local.
