# Architecture globale hybride SSR / React CSR

```mermaid
flowchart TB
  subgraph Presentation["1. Présentation"]
    direction TB
    SSR["Navigateur — HTML SSR"]
    React["Navigateur — composants React CSR"]
    MVC["Spring MVC / Thymeleaf"]
    REST["Contrôleurs REST JSON"]
    SSR <-->|HTML et navigation HTTP| MVC
    React <-->|Fetch HTTP et DTO JSON| REST
    MVC -.->|Coquille HTML et bundle| React
  end
  subgraph Application["2. Application"]
    API["Services applicatifs et DTO"]
  end
  subgraph Metier["3. Métier"]
    Services["Services et règles métier"]
  end
  subgraph Persistence["4. Persistance"]
    JPA["Repositories Spring Data JPA et entités"]
  end
  DB[("PostgreSQL")]
  MVC --> API
  MVC --> Services
  REST --> API
  REST --> Services
  API --> Services
  Services --> JPA
  JPA --> DB
```

Le navigateur reçoit les pages SSR construites par Thymeleaf. Sur les huit écrans de gestion, une coquille contient un point de montage React. ReactDOM crée les composants dans le navigateur, appelle REST avec Fetch, stocke les DTO et met à jour le DOM lorsque l'état change. Les deux parcours réutilisent la même session Spring Security (cookie de session et CSRF) et les services métier communs.

Les quatre couches sont logiques : les contrôleurs peuvent appeler directement certains services métier, notamment sur les routes d'administration. Le déploiement comprend le navigateur et deux conteneurs (Spring Boot et PostgreSQL). L'étape Node du Dockerfile ne sert qu'à compiler le bundle React ; aucun serveur React séparé n'est déployé.
