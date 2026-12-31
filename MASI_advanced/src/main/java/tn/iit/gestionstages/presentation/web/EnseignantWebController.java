package tn.iit.gestionstages.presentation.web;

import java.util.Objects;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.StageService;

@Controller
@RequestMapping("/enseignant")
public class EnseignantWebController {

    private final EnseignantService enseignantService;
    private final StageService stageService;
    public EnseignantWebController(EnseignantService enseignantService, StageService stageService) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
    }

    @GetMapping
    public String home(Model model) {
        Long enseignantId = SecurityUtils.requireEnseignantId();
        model.addAttribute("enseignant", enseignantService.obtenirParId(enseignantId));
        model.addAttribute("stages", stageService.obtenirTous().stream()
                .filter(s -> Objects.equals(s.getEnseignant().getId(), enseignantId))
                .toList());
        return "enseignant/home";
    }

    @GetMapping("/reunions")
    public String reunions() {
        return "enseignant/reunions";
    }

    @GetMapping("/observations")
    public String observations() {
        return "enseignant/observations";
    }

    @GetMapping("/avancements")
    public String avancements() {
        return "enseignant/avancements";
    }
}
