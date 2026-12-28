# Recette — intégration SSR / CSR

## Objectif

Vérifier que Spring Boot sert les vues Thymeleaf, le module React et l’API sur le seul port publié, 8089. Docker compile React pendant la construction de l’image et Maven intègre le fichier JavaScript au JAR.

## Carte des écrans

| Écran | Rendu |
|---|---|
| /login | SSR : formulaire |
| /admin, /admin/statistiques | SSR : statistiques intégrées à la page |
| /enseignant | SSR : liste de stages affectés |
| /admin/etudiants, /admin/enseignants, /admin/entreprises | CSR : lecture, création, modification, suppression |
| /admin/stages | CSR : liste, références, CRUD et affectation |
| /enseignant/reunions | CSR : liste, création, suppression |
| /enseignant/observations | CSR : liste, ajout |
| /enseignant/avancements | CSR : listes et validations |
| /etudiant | Hybride : identité et stage SSR ; avancements, livrables, observations CSR |

Les pages CSR utilisent des coquilles Thymeleaf pour le layout, la session et la navigation. Les données des tableaux et des sélecteurs sont récupérées par GET. Les opérations disponibles précédemment sont conservées.

## Démarrage

1. Créer .env à partir de .env.example (aucun secret utilisateur n'est inclus dans le ZIP).
2. Choisir un mot de passe PostgreSQL. En cas de volume existant, conserver sa configuration.
3. docker compose config --quiet
4. docker compose up -d --build
5. docker compose ps puis docker compose logs -f backend
6. Ouvrir http://localhost:8089/login et utiliser les comptes de démonstration documentés dans le README.

## Scénarios de validation sur environnement réel

Ouvrir F12 > Network. Activer Preserve log, filtrer Fetch/XHR. Après chaque action, contrôler le statut HTTP, le JSON, le changement du DOM et l'absence de nouvelle requête de type Document. Ne pas tester les suppressions sur des données importantes.

| Rôle | Action | Résultat attendu |
|---|---|---|
| Admin | Ouvrir Étudiants, Enseignants, Entreprises | GET de chaque liste, rendu des lignes |
| Admin | Créer, éditer et supprimer une personne ou entreprise de test sans relation | POST 201, PUT 200, DELETE 204 ; GET de relecture |
| Admin | Créer, modifier, affecter un enseignant et supprimer un stage de test sans dépendance | GET des références et stages, POST/PUT/PATCH/DELETE, réaffichage |
| Admin | Créer avec dates invalides / email invalide | Erreur API, message visible, pas de réinitialisation du formulaire |
| Enseignant | Ouvrir les réunions, créer et supprimer une réunion de test | GET, POST et DELETE ; tableau actualisé |
| Enseignant | Ajouter une observation | POST, GET, observation affichée |
| Enseignant | Valider un avancement et un livrable | PATCH, GET ; statut final, bouton de validation retiré |
| Étudiant | Consulter son espace | GET avec stageId, données du stage uniquement |
| Étudiant | Déclarer un avancement et déposer un livrable | POST, GET ; nouvelles lignes affichées |
| Étudiant | Consulter les observations de son encadrant | GET, affichage de la liste |
| Tous | Se connecter avec le mauvais rôle / tester après expiration | Refus 401/403, message ; aucun contournement des droits |
| Tous | Simuler une coupure réseau pendant une mutation | Message d'erreur, aucune annonce de succès non confirmé |

Pour vérifier le SSR, ouvrir `/admin/statistiques` ou `/enseignant`. Le code source du document contient les données et ne charge pas React. Sur `/admin/etudiants`, vérifier que le code source contient `data-react-page="etudiants"` et charge `/js/react-app.js`. Dans l’inspecteur DOM, vérifier que React affiche les lignes après la requête GET.

## Architecture et sécurité

Les quatre couches logiques identifiées sont présentation, application, métier et persistance. Le déploiement comprend deux services Docker (Spring Boot et PostgreSQL) et le navigateur. Les scripts réutilisent la session et le jeton CSRF de l'interface existante ; toutes les règles d'autorisation restent côté serveur. Le rendu affiche les données par textContent et les liens sont limités à HTTP/HTTPS.

## Limites de vérification

Les tests de `frontend/tests` exécutent le module React compilé dans jsdom avec une API simulée et vérifient les templates HTML. Les tests Maven et la recette Docker complètent ces vérifications pour le rendu Thymeleaf, les autorisations et la persistance.
