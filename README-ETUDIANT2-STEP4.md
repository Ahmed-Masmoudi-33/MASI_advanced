# Étudiant 2 — Étape 4 : avancements, validation et livrables

Complément incrémental : 12 fichiers nouveaux. Extraire à la racine de MASI_advanced.
Pré-requis : étapes 1, 2 et 3 validées ; configuration Docker de l'équipe opérationnelle.
Aucune classe existante de l'étudiant 3, ni configuration ni fichier précédemment livré n'est modifié.

## Exécution

PowerShell, avec le même POSTGRES_PASSWORD que lors de l'initialisation du volume :
```powershell
docker compose up -d --build backend
docker compose logs --tail=40 backend
```
Attendre "Started GestionStagesApplication". Ne pas supprimer les volumes.
Tests automatisés (sans PostgreSQL, si Maven est disponible localement) :
```powershell
.\mvnw.cmd "-Dtest=AvancementControllerTest,LivrableControllerTest" test
```
31 tests MockMvc avec services métiers réels et repositories simulés. Analyse syntaxique Java effectuée ; compilation Maven et exécution des tests non vérifiées dans l'environnement de l'assistant.

## Contrat REST

| Méthode | Endpoint | Résultat |
|---|---|---|
| GET | /api/avancements | 200 |
| GET | /api/avancements/{id} | 200 ou 404 |
| POST | /api/avancements | 201 |
| PUT | /api/avancements/{id} | 200 |
| PATCH | /api/avancements/{id}/validation | 200 |
| DELETE | /api/avancements/{id} | 204 si non validé |
| GET | /api/livrables | 200 |
| GET | /api/livrables/{id} | 200 ou 404 |
| POST | /api/livrables | 201 |
| PUT | /api/livrables/{id} | 200 |
| DELETE | /api/livrables/{id} | 204 |

Les listes acceptent stageId, etudiantId et enseignantId; avancements accepte en plus statut.
Filtres optionnels, cumulables (ET), en mémoire comme dans les étapes 2 et 3.
DTO sans graphe JPA : réponses contenant stageId et champs propres à la ressource.

## Convention de validation de la progression

Le modèle existant possède EN_ATTENTE, EN_COURS et TERMINE, sans statut VALIDE ni date/auteur de validation.
Pour préserver cette base, l'interface de démonstration interprète TERMINE comme « validé par l'encadrant ».
- POST/PUT : EN_ATTENTE ou EN_COURS seulement. TERMINE envoyé directement produit 400.
- PATCH /api/avancements/{id}/validation sans corps : passe au statut TERMINE et préserve tous les autres champs.
- Une nouvelle validation du même avancement est idempotente (200).
- PUT/DELETE d'un avancement TERMINE produit 409, évitant d'effacer ou réécrire une validation.
- Limite : il ne s'agit pas d'une validation authentifiée, ni d'une preuve d'auteur. Les anciennes données TERMINE sont interprétées selon cette convention. L'application de démonstration n'assure ni contrôle d'identité ni contrôle d'accès. Une vraie gestion nécessiterait des rôles authentifiés et un statut ou des champs de validation dédiés.

## Tests Postman manuels (aucune collection à importer)

Base : http://localhost:8089
Utiliser un stage de test existant : GET /api/stages, noter S = id, E = etudiant.id, T = enseignant.id.
Remplacer 10 dans les données d'exemple par S.
Pour POST/PUT : Body > raw > JSON. Pour GET/DELETE/PATCH validation : Body > none.

### A. Avancement non validé (CRUD)

1. POST /api/avancements — 201 :
```json
{
  "stageId": 10,
  "description": "Développement des contrôleurs REST",
  "dateDeclaration": "2027-03-10",
  "statut": "EN_ATTENTE"
}
```
Noter A = id retourné.
2. GET /api/avancements — 200, A présent.
3. GET /api/avancements/A — 200, statut EN_ATTENTE.
4. GET /api/avancements?stageId=S — 200, A présent.
5. GET /api/avancements?etudiantId=E — 200, A présent.
6. GET /api/avancements?enseignantId=T&statut=EN_ATTENTE — 200, A présent.
7. PUT /api/avancements/A — 200 :
```json
{
  "stageId": 10,
  "description": "Contrôleurs REST terminés, tests en cours",
  "dateDeclaration": "2027-03-11",
  "statut": "EN_COURS"
}
```
8. POST /api/avancements avec {} — 400.
9. POST /api/avancements avec statut TERMINE et le reste valide — 400.
10. POST /api/avancements avec stageId inexistant et le reste valide — 404.
11. DELETE /api/avancements/A — 204 (car non validé).
12. GET /api/avancements/A — 404.

### B. Validation par l'encadrant (démo)

1. POST /api/avancements avec le corps A1, relever un nouvel ID AV. Peut également choisir EN_COURS.
2. PATCH /api/avancements/AV/validation — sans corps ; 200, statut TERMINE, autres champs conservés.
3. PATCH /api/avancements/AV/validation de nouveau — 200, sans modification supplémentaire.
4. GET /api/avancements?stageId=S&statut=TERMINE — 200, AV présent.
5. PUT /api/avancements/AV avec corps A7 — 409, verrouillé.
6. DELETE /api/avancements/AV — 409, verrouillé.
7. PATCH /api/avancements/999999999/validation (si ID inexistant) — 404.

Conserver cet avancement validé et son stage pour la démo et les statistiques.

### C. Dépôt de livrable

1. POST /api/livrables — 201 :
```json
{
  "stageId": 10,
  "titre": "Rapport de stage",
  "description": "Première version du rapport",
  "lien": "https://example.com/rapport.pdf",
  "dateDepot": "2027-03-10"
}
```
Noter L = id retourné.
L'API stocke les informations et un lien HTTP/HTTPS; elle n'envoie ni ne télécharge de fichier. Les liens d'exemple n'ont pas besoin d'exister pour tester le stockage.

2. GET /api/livrables — 200, L présent.
3. GET /api/livrables/L — 200.
4. GET /api/livrables?stageId=S — 200, L présent.
5. GET /api/livrables?enseignantId=T&etudiantId=E — 200, L présent.
6. PUT /api/livrables/L — 200 :
```json
{
  "stageId": 10,
  "titre": "Rapport de stage V2",
  "description": "Version corrigée",
  "lien": "https://example.com/rapport-v2.pdf",
  "dateDepot": "2027-03-12"
}
```
7. POST /api/livrables avec {} — 400.
8. POST /api/livrables avec corps C1 et lien = "ftp://example.com/file" — 400.
9. POST /api/livrables avec corps C1 et stageId inexistant — 404.
10. DELETE /api/livrables/L — 204.
11. GET /api/livrables/L — 404.

Ne supprimer aucun enregistrement provenant d'un autre étudiant. Garder le stage de test et les références pour les statistiques et l'interface.

## Git

Après validation uniquement :
```bash
git add src/main/java/tn/iit/gestionstages/application/dto/request/AvancementRequest.java src/main/java/tn/iit/gestionstages/application/dto/request/LivrableRequest.java
git add src/main/java/tn/iit/gestionstages/application/dto/response/AvancementResponse.java src/main/java/tn/iit/gestionstages/application/dto/response/LivrableResponse.java
git add src/main/java/tn/iit/gestionstages/application/service/AvancementApiService.java src/main/java/tn/iit/gestionstages/application/service/LivrableApiService.java
git add src/main/java/tn/iit/gestionstages/entity/FabriqueAvancementsLivrables.java
git add src/main/java/tn/iit/gestionstages/presentation/rest/controllers/AvancementController.java src/main/java/tn/iit/gestionstages/presentation/rest/controllers/LivrableController.java
git add src/test/java/tn/iit/gestionstages/presentation/rest/AvancementControllerTest.java src/test/java/tn/iit/gestionstages/presentation/rest/LivrableControllerTest.java
git add README-ETUDIANT2-STEP4.md
git diff --cached --stat
git commit -m "feat(api): add progress validation and deliverable APIs"
```
Ne jamais committer .env ou des mots de passe.
