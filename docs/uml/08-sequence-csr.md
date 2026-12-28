# Séquence CSR — validation d'un avancement

```mermaid
sequenceDiagram
  actor Ens as Enseignant
  participant JS as Navigateur / JavaScript
  participant MVC as EnseignantWebController
  participant API as AvancementController
  participant Acces as AccesMetier
  participant Svc as AvancementApiService
  participant DB as PostgreSQL

  Ens->>JS: Ouvrir les validations
  JS->>MVC: GET /enseignant/avancements
  MVC-->>JS: HTML de la coquille et scripts
  JS->>API: GET /api/avancements (session)
  API->>Svc: lister (filtre enseignant)
  Svc->>DB: Lire via service et repository
  DB-->>Svc: Données
  API-->>JS: JSON (DTO)
  JS->>JS: Construire le tableau dans le DOM
  Ens->>JS: Cliquer Valider
  JS->>API: PATCH /api/avancements/{id}/validation + CSRF
  API->>Acces: exigerEnseignantDuStage
  API->>Svc: valider(id)
  Svc->>DB: UPDATE statut TERMINE
  API-->>JS: JSON
  JS->>API: GET /api/avancements
  API->>Svc: lister (filtre enseignant)
  Svc->>DB: Lire via service et repository
  DB-->>Svc: Données actualisées
  API-->>JS: JSON actualisé
  JS->>JS: Reconstruire le tableau sans rechargement
  JS-->>Ens: Statut TERMINE et message de succès
```

Le navigateur charge également les stages et les livrables en parallèle, via leurs endpoints REST, pour afficher les sujets et rafraîchir les deux listes. Le serveur applique les droits d'accès ; le rendu des lignes se fait dans le navigateur.
