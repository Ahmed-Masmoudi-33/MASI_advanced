# Gestion des stages (MASI_advanced)

Application Spring Boot pour un établissement universitaire : gestion des étudiants en stage, entreprises d'accueil, enseignants encadrants et suivi (réunions, observations, avancements, livrables).

## Architecture UI

Interface **hybride SSR/CSR** : un seul frontend, deux modes de rendu complémentaires.

- **SSR (Thymeleaf)** : connexion, navigation, tableaux de bord administrateur et enseignant, statistiques, identité et stage principal de l’étudiant.
- **CSR (JavaScript + Fetch)** : listes, formulaires et actions de gestion (étudiants, enseignants, entreprises, stages, réunions, observations, validations et espace étudiant). Les tableaux sont alimentés à partir des DTO JSON (GET /api/**). Chaque mutation appelle l’API, puis actualise les données et reconstruit le DOM **sans rechargement de document**.
- **Séparation logique** : présentation (MVC et REST), application (DTO et services d’API), métier (services), persistance (repositories et entités JPA). Certaines routes appellent directement les services métier : quatre couches logiques, pas quatre processus distants.
- **Déploiement physique** : navigateur, conteneur Spring Boot, conteneur PostgreSQL. Aucun frontend React, Angular ou serveur Node supplémentaire.

Une session Spring Security et le jeton CSRF servent à la fois les pages et l’API.

## Comptes de démonstration

Activés si `app.seed.enabled=true` (défaut) et qu'aucun compte `admin@demo.local` n'existe encore.

| Rôle | Email | Mot de passe |
|------|-------|--------------|
| Admin | `admin@demo.local` | `Admin123!` |
| Enseignant | `m.zayani@demo.local` | `Enseignant123!` |
| Enseignant | `l.karray@demo.local` | `Enseignant123!` |
| Étudiant | `amine.benali@demo.local` | `Etudiant123!` |
| Étudiant | `sara.trabelsi@demo.local` | `Etudiant123!` |

Les comptes créés ensuite via l'admin (nouvel étudiant / enseignant) utilisent le mot de passe initial `ChangeMe123!`.

## URLs

| URL | Accès |
|-----|--------|
| http://localhost:8089/login | Connexion |
| http://localhost:8089/admin | Administrateur |
| http://localhost:8089/enseignant | Enseignant |
| http://localhost:8089/etudiant | Étudiant |
| http://localhost:8089/api/** | API REST (session authentifiée) |
| http://localhost:8089/actuator/health | Santé |

## Docker Compose

```bash
test -f .env || cp .env.example .env
# définir POSTGRES_PASSWORD dans .env
docker compose up --build -d
docker compose logs -f backend
```

Arrêt sans perdre les données : `docker compose down`  
(Ne pas ajouter `-v` si vous voulez conserver PostgreSQL.)

Sous Windows PowerShell (depuis le dossier contenant compose.yaml) :

~~~powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
# choisir le mot de passe PostgreSQL si nécessaire avant le premier lancement
docker compose config --quiet
docker compose up -d --build
docker compose ps
docker compose logs -f backend
~~~

Le fichier .env est local et absent de l'archive. Ne pas le publier sur GitHub. Si un volume PostgreSQL existe déjà, conserver le même mot de passe. Arrêter un ancien backend local si le port 8089 est occupé.

## Lancement local (Maven)

Recommandé : PostgreSQL dans un conteneur (port **5433**, pour ne pas entrer en conflit avec un Postgres système sur 5432), application Spring Boot sur la machine.

**1. Base (une fois) :**

```bash
docker run -d --name gestion-stages-pg-local \
  -e POSTGRES_DB=gestion_stages \
  -e POSTGRES_USER=gestionstages \
  -e POSTGRES_PASSWORD=local-only-change-this-password \
  -p 5433:5432 \
  postgres:18-alpine
```

Si le conteneur existe déjà : `docker start gestion-stages-pg-local`

**2. Application :**

```bash
cd MASI_advanced
export DB_URL='jdbc:postgresql://localhost:5433/gestion_stages'
export DB_USERNAME='gestionstages'
export DB_PASSWORD='local-only-change-this-password'
./mvnw spring-boot:run
```

Ouvrir http://localhost:8089/login

**Arrêt :** `Ctrl+C` dans le terminal Maven. La base peut rester : `docker stop gestion-stages-pg-local`.

Si vous utilisez un PostgreSQL installé sur la machine (port 5432), créez la base `gestion_stages` et exportez `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` en conséquence.

## Tests

```bash
./mvnw test
```

## Tests du CSR

Voir [le guide de recette CSR](docs/RECETTE-CSR.md). Tests DOM sans dépendances (Node) :

~~~bash
node --test tests/csr/dom.test.cjs
~~~

Suite navigateur Playwright optionnelle (vrais scripts avec API simulée) :

~~~bash
cd tests/csr
npm install
npx playwright install chromium
npm test
~~~

Ces tests ne remplacent pas une recette réelle Spring Boot et PostgreSQL. Node n'est pas nécessaire pour exécuter l'application Docker.

## UML (rapport)

Diagrammes Mermaid dans [`docs/uml/`](docs/uml/).
