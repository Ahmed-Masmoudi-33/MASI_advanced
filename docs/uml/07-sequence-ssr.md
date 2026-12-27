# Séquence SSR — connexion puis accueil admin

```mermaid
sequenceDiagram
  actor User
  participant Login as login.html
  participant Sec as Spring Security
  participant Admin as AdminWebController
  participant Svc as StatistiqueApiService
  participant DB as PostgreSQL

  User->>Login: GET /login
  Login-->>User: formulaire HTML
  User->>Sec: POST /login (email, password)
  Sec->>DB: charger CompteUtilisateur
  Sec-->>User: redirect /admin + cookie session
  User->>Admin: GET /admin
  Admin->>Svc: obtenirStatistiques
  Svc->>DB: agrégats
  Admin-->>User: home.html SSR
```
