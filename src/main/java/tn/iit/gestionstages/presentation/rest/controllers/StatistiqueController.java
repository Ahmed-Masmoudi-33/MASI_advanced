package tn.iit.gestionstages.presentation.rest.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.application.dto.response.StatistiquesResponse;
import tn.iit.gestionstages.application.service.StatistiqueApiService;

@RestController
@RequestMapping("/api/statistiques")
public class StatistiqueController {
    private final StatistiqueApiService service;

    public StatistiqueController(StatistiqueApiService service) {
        this.service = service;
    }

    @GetMapping
    public StatistiquesResponse obtenir() {
        return service.obtenirStatistiques();
    }
}
