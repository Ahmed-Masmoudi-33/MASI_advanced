package tn.iit.gestionstages.presentation.web;

import java.util.Objects;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

@Controller
@RequestMapping("/enseignant")
public class EnseignantWebController {

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final AvancementService avancementService;
    private final LivrableService livrableService;

    public EnseignantWebController(
            EnseignantService enseignantService,
            StageService stageService,
            ReunionService reunionService,
            ObservationService observationService,
            AvancementService avancementService,
            LivrableService livrableService) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.reunionService = reunionService;
        this.observationService = observationService;
        this.avancementService = avancementService;
        this.livrableService = livrableService;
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
    public String reunions(Model model) {
        Long enseignantId = SecurityUtils.requireEnseignantId();
        model.addAttribute("enseignantId", enseignantId);
        model.addAttribute("stages", stageService.obtenirTous().stream()
                .filter(s -> Objects.equals(s.getEnseignant().getId(), enseignantId))
                .toList());
        model.addAttribute("reunions", reunionService.obtenirToutes().stream()
                .filter(r -> Objects.equals(r.getStage().getEnseignant().getId(), enseignantId))
                .toList());
        return "enseignant/reunions";
    }

    @GetMapping("/observations")
    public String observations(Model model) {
        Long enseignantId = SecurityUtils.requireEnseignantId();
        model.addAttribute("stages", stageService.obtenirTous().stream()
                .filter(s -> Objects.equals(s.getEnseignant().getId(), enseignantId))
                .toList());
        model.addAttribute("observations", observationService.obtenirToutes().stream()
                .filter(o -> Objects.equals(o.getStage().getEnseignant().getId(), enseignantId))
                .toList());
        return "enseignant/observations";
    }

    @GetMapping("/avancements")
    public String avancements(Model model) {
        Long enseignantId = SecurityUtils.requireEnseignantId();
        model.addAttribute("avancements", avancementService.obtenirTous().stream()
                .filter(a -> Objects.equals(a.getStage().getEnseignant().getId(), enseignantId))
                .toList());
        model.addAttribute("livrables", livrableService.obtenirTous().stream()
                .filter(l -> Objects.equals(l.getStage().getEnseignant().getId(), enseignantId))
                .toList());
        return "enseignant/avancements";
    }
}
