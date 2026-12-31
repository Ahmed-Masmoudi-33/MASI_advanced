# Étudiant 2 — Étape 5 : statistiques

Dernière étape de l'API REST. Extraire ce complément à la racine de MASI_advanced, après les étapes 1 à 4.
L'archive contient 5 nouveaux fichiers. Aucun fichier de l'étudiant 3 ni de la configuration Docker n'est modifié.

## Exécution

```powershell
docker compose up -d --build backend
docker compose logs --tail=40 backend
```

Conserver le même mot de passe PostgreSQL Docker et les volumes existants. Attendre le démarrage de Spring Boot.

Tests automatisés facultatifs :
```powershell
.\mvnw.cmd "-Dtest=StatistiqueControllerTest" test
```
3 tests avec vrai StatistiqueApiService et données simulées des services métier. Le build Maven et leur exécution restent à vérifier localement.

## Endpoint

GET http://localhost:8089/api/statistiques — sans corps, 200 OK.

Exemple illustratif (les valeurs réelles dépendent de votre base) :

```json
{
  "totalEtudiants": 2,
  "totalEnseignants": 2,
  "totalEntreprises": 1,
  "totalStages": 3,
  "totalReunions": 2,
  "totalObservations": 3,
  "totalAvancements": 2,
  "totalLivrables": 1,
  "stagesParStatut": {
    "PLANIFIE": 0,
    "EN_COURS": 1,
    "TERMINE": 1,
    "ANNULE": 1
  },
  "stagesParAnneeUniversitaire": {
    "2025-2026": 1,
    "2026-2027": 2
  },
  "avancementsParStatut": {
    "EN_ATTENTE": 1,
    "EN_COURS": 0,
    "TERMINE": 1
  },
  "tauxStagesTermines": 33.33
}
```

### Définitions
- Total des ressources : nombre de lignes retournées par chaque service métier, sans filtre.
- stagesParStatut : effectif de chaque statut stage, toutes les catégories sont présentes, y compris zéro.
- stagesParAnneeUniversitaire : regroupement par année universitaire déclarée.
- avancementsParStatut : effectif de chaque catégorie d'avancement, toutes les catégories sont présentes.
- tauxStagesTermines : 100 × stages TERMINE / totalStages, arrondi à deux décimales. Le dénominateur inclut les stages annulés. Zéro si la base ne contient aucun stage.
- TERMINE dans les avancements correspond à la convention de validation de la démo (pas d'identité ni date de validation).

Les données sont globales (elles serviront au tableau de bord administrateur du CSR). Ce n'est pas un endpoint authentifié.

## Vérification manuelle dans Postman

1. GET /api/statistiques (200). Vérifier les 8 totaux.
2. GET /api/etudiants, /api/enseignants, /api/entreprises, /api/stages, /api/reunions, /api/observations, /api/avancements, /api/livrables : comparer le nombre d'éléments aux totaux correspondants.
3. GET /api/stages?statut=EN_COURS : la longueur de la liste doit correspondre à stagesParStatut.EN_COURS. Faire de même pour PLANIFIE, TERMINE et ANNULE.
4. Vérifier que la somme des valeurs stagesParStatut et stagesParAnneeUniversitaire égale totalStages.
5. Vérifier que la somme des valeurs avancementsParStatut égale totalAvancements.
6. Vérifier le taux avec la formule décrite ci-dessus.
7. Créer un étudiant de test temporaire via POST /api/etudiants, puis relancer GET /api/statistiques : totalEtudiants doit augmenter de 1. Supprimer uniquement cet étudiant de test, puis relancer l'endpoint : le total doit revenir au niveau précédent.
8. Si vous avez un stage de test non terminé sans aucun autre utilisateur qui le modifie, passer son statut à TERMINE via PUT /api/stages/{id} (en conservant tous les autres champs de la requête). Vérifier que les statistiques de statuts se mettent à jour. Restaurer le statut initial si nécessaire.

Ne pas supprimer les données des coéquipiers et ne pas vider la base pour tester le cas zéro.

## Architecture
StatistiqueController -> StatistiqueApiService -> services des 8 entités -> repositories -> PostgreSQL.
Pas de nouveau repository. Chaque consultation agrège les listes existantes dans une transaction en lecture seule. Pour un grand volume, les agrégats SQL/JPA (COUNT/GROUP BY) seraient plus efficaces; cette version est adaptée au mini-projet.
L'API ne met pas en cache les statistiques.

## Commit après validation
```bash
git add src/main/java/tn/iit/gestionstages/application/dto/response/StatistiquesResponse.java
git add src/main/java/tn/iit/gestionstages/application/service/StatistiqueApiService.java
git add src/main/java/tn/iit/gestionstages/presentation/rest/controllers/StatistiqueController.java
git add src/test/java/tn/iit/gestionstages/presentation/rest/StatistiqueControllerTest.java
git add README-ETUDIANT2-STEP5.md
git diff --cached --stat
git commit -m "feat(api): expose internship dashboard statistics"
```

Prochaine étape : CSR avec coquille Thymeleaf + JavaScript Fetch API, pour les trois acteurs (sans authentification réelle).

> Étapes historiques : pour l’état final de l’interface, voir README.md et docs/RECETTE-CSR.md.
