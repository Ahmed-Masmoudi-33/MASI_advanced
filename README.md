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

## Lancement local

```bash
export DB_PASSWORD='...'
# optionnel : DB_URL, DB_USERNAME
./mvnw spring-boot:run
```

## Tests

```bash
./mvnw test
```

## UML (rapport)

Diagrammes Mermaid dans [`docs/uml/`](docs/uml/).
