# Diagramme de paquetages

```mermaid
flowchart TB
  subgraph presentation [presentation]
    web[presentation.web]
    rest[presentation.rest]
  end
  subgraph security [security]
    sec[security + config SecurityConfig]
  end
  subgraph application [application]
    api[application.service]
    dto[application.dto]
  end
  subgraph metier [métier]
    service[service]
  end
  subgraph persistance [persistance]
    repo[repository]
    entity[entity]
  end

  web --> service
  web --> api
  rest --> api
  rest --> sec
  api --> service
  api --> dto
  service --> repo
  repo --> entity
  sec --> repo
```

Les pages Thymeleaf et le JavaScript Fetch partagent la même session Spring Security.
