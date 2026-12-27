# Gestion des stages (MASI_advanced)

Application Spring Boot pour un établissement universitaire : gestion des étudiants en stage, entreprises d'accueil, enseignants encadrants et suivi (réunions, observations, avancements, livrables).

## Architecture UI

Interface **hybride** (invisible pour l'utilisateur) :

- **SSR (Thymeleaf)** : login, layout, pages rôle avec données initiales
- **CSR (Fetch)** : créations / mises à jour / suppressions via `/api/**` sans rechargement complet

Une session Spring Security sert à la fois les pages et l'API.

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
cp .env.example .env
# définir POSTGRES_PASSWORD dans .env
docker compose up --build -d
docker compose logs -f backend
```

Arrêt sans perdre les données : `docker compose down`  
(Ne pas ajouter `-v` si vous voulez conserver PostgreSQL.)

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

## UML (rapport)

Diagrammes Mermaid dans [`docs/uml/`](docs/uml/).
