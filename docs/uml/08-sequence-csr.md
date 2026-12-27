# Séquence CSR — validation d'un avancement

```mermaid
sequenceDiagram
  actor Ens as Enseignant
  participant Page as enseignant/avancements.html
  participant JS as enseignant-suivi.js
  participant API as AvancementController
  participant Acces as AccesMetier
  participant Svc as AvancementApiService
  participant DB as PostgreSQL

  Ens->>Page: GET /enseignant/avancements (SSR)
  Page-->>Ens: tableau initial
  Ens->>JS: clic Valider
  JS->>API: PATCH /api/avancements/{id}/validation + CSRF
  API->>Acces: exigerEnseignantDuStage
  API->>Svc: valider(id)
  Svc->>DB: UPDATE statut TERMINE
  API-->>JS: JSON
  JS-->>Ens: reload liste
```
