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
  AdminWebController --> StatistiqueApiService
  EnseignantWebController --> StageService
  EtudiantWebController --> StageService
  class CsrJs {
    <<browser>>
    DOM + tables + listes
  }
  CsrJs --> ApiJs
  ApiJs --> StageController
  ApiJs --> AvancementController
```

SSR fournit la coquille et les tableaux de bord ; les écrans CSR récupèrent les données et construisent le DOM via `/api/**`.
