package tn.iit.gestionstages.presentation.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.gestionstages.application.service.StatistiqueApiService;

@Controller
@RequestMapping("/admin")
public class AdminWebController {

    private final StatistiqueApiService statistiqueApiService;

    public AdminWebController(StatistiqueApiService statistiqueApiService) {
        this.statistiqueApiService = statistiqueApiService;
    }

    @GetMapping
    public String home(Model model) {
        model.addAttribute("stats", statistiqueApiService.obtenirStatistiques());
        return "admin/home";
    }

    @GetMapping("/etudiants")
    public String etudiants() {
        return "admin/etudiants";
    }

    @GetMapping("/enseignants")
    public String enseignants() {
        return "admin/enseignants";
    }

    @GetMapping("/entreprises")
    public String entreprises() {
        return "admin/entreprises";
    }

    @GetMapping("/stages")
    public String stages() {
        return "admin/stages";
    }

    @GetMapping("/statistiques")
    public String statistiques(Model model) {
        model.addAttribute("stats", statistiqueApiService.obtenirStatistiques());
        return "admin/statistiques";
    }
}
