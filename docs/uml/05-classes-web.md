# Classes — présentation web hybride

```mermaid
classDiagram
  class LoginController
  class AdminWebController
  class EnseignantWebController
  class EtudiantWebController
  class ApiJs {
    <<browser>>
    Fetch + CSRF
  }

  LoginController --> SecurityConfig
  AdminWebController --> StageService
  AdminWebController --> StatistiqueApiService
  EnseignantWebController --> StageService
  EtudiantWebController --> StageService
  ApiJs --> StageController
  ApiJs --> AvancementController
```

SSR fournit la coquille et le premier rendu ; CSR met à jour via `/api/**`.
