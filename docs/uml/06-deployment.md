# Déploiement

```mermaid
flowchart LR
  browser[Navigateur]
  subgraph compose [Docker Compose]
    backend[backend Spring Boot :8089]
    postgres[postgres]
    vol[(postgres_data)]
  end
  browser -->|HTTPS session cookie| backend
  backend -->|JDBC| postgres
  postgres --> vol
```
