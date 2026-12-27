package tn.iit.gestionstages.presentation.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.gestionstages.application.service.StatistiqueApiService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

@Controller
@RequestMapping("/admin")
public class AdminWebController {

    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final StageService stageService;
    private final StatistiqueApiService statistiqueApiService;

    public AdminWebController(
            EtudiantService etudiantService,
            EnseignantService enseignantService,
            EntrepriseService entrepriseService,
            StageService stageService,
            StatistiqueApiService statistiqueApiService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
        this.statistiqueApiService = statistiqueApiService;
    }

    @GetMapping
    public String home(Model model) {
        model.addAttribute("stats", statistiqueApiService.obtenirStatistiques());
        return "admin/home";
    }

    @GetMapping("/etudiants")
    public String etudiants(Model model) {
        model.addAttribute("etudiants", etudiantService.obtenirTous());
        return "admin/etudiants";
    }

    @GetMapping("/enseignants")
    public String enseignants(Model model) {
        model.addAttribute("enseignants", enseignantService.obtenirTous());
        return "admin/enseignants";
    }

    @GetMapping("/entreprises")
    public String entreprises(Model model) {
        model.addAttribute("entreprises", entrepriseService.obtenirToutes());
        return "admin/entreprises";
    }

    @GetMapping("/stages")
    public String stages(Model model) {
        model.addAttribute("stages", stageService.obtenirTous());
        model.addAttribute("etudiants", etudiantService.obtenirTous());
        model.addAttribute("enseignants", enseignantService.obtenirTous());
        model.addAttribute("entreprises", entrepriseService.obtenirToutes());
        return "admin/stages";
    }

    @GetMapping("/statistiques")
    public String statistiques(Model model) {
        model.addAttribute("stats", statistiqueApiService.obtenirStatistiques());
        return "admin/statistiques";
    }
}
