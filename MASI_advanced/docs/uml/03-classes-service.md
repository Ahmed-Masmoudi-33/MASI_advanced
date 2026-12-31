# Classes — service / repository

```mermaid
classDiagram
  class CompteService {
    +creerAdmin(...)
    +creerPourEtudiant(...)
    +creerPourEnseignant(...)
  }
  class StageService {
    +obtenirTous()
    +creer(stage)
    +modifier(id, stage)
  }
  class CompteUtilisateurRepository
  class StageRepository

  CompteService --> CompteUtilisateurRepository
  StageService --> StageRepository
```

Les services métier existants restent le point d'entrée des règles (emails uniques, un seul stage `EN_COURS`, etc.).
