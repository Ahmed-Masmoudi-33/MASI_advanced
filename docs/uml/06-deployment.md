# Déploiement

```mermaid
flowchart LR
  browser[Navigateur]
  subgraph compose [Docker Compose]
    backend[backend Spring Boot :8089]
    postgres[postgres]
    vol[(postgres_data)]
  end
  browser -->|HTTP local + cookie de session| backend
  backend -->|JDBC| postgres
  postgres --> vol
```
