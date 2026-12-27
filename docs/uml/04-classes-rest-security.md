# Classes — REST et sécurité

```mermaid
classDiagram
  class SecurityConfig
  class CompteDetails
  class AccesMetier {
    +stageAccessible(id)
    +exigerAdmin()
    +exigerEnseignantDuStage(id)
    +exigerEtudiantDuStage(id)
  }
  class StageController
  class StageApiService

  SecurityConfig --> CompteDetails
  StageController --> StageApiService
  StageController --> AccesMetier
  AccesMetier --> StageService
```

L'API filtre selon le rôle : admin global, enseignant/étudiant limités à leurs stages.
