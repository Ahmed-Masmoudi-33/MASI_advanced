# Classes — entity

```mermaid
classDiagram
  class CompteUtilisateur {
    Long id
    String email
    String motDePasse
    RoleCompte role
  }
  class RoleCompte {
    <<enumeration>>
    ADMIN
    ENSEIGNANT
    ETUDIANT
  }
  class Etudiant
  class Enseignant
  class Entreprise
  class Stage
  class Reunion
  class Observation
  class Avancement
  class Livrable

  CompteUtilisateur --> RoleCompte
  CompteUtilisateur --> Etudiant
  CompteUtilisateur --> Enseignant
  Etudiant --> Stage
  Enseignant --> Stage
  Entreprise --> Stage
  Stage --> Reunion
  Stage --> Observation
  Stage --> Avancement
  Stage --> Livrable
```

`CompteUtilisateur` ajoute l'authentification sans modifier le cœur métier des stages.
