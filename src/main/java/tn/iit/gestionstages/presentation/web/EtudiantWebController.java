package tn.iit.gestionstages.presentation.web;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.StageService;

@Controller
@RequestMapping("/etudiant")
public class EtudiantWebController {

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final AvancementService avancementService;
    private final LivrableService livrableService;
    private final ObservationService observationService;

    public EtudiantWebController(
            EtudiantService etudiantService,
            StageService stageService,
            AvancementService avancementService,
            LivrableService livrableService,
            ObservationService observationService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.avancementService = avancementService;
        this.livrableService = livrableService;
        this.observationService = observationService;
    }

    @GetMapping
    public String home(Model model) {
        Long etudiantId = SecurityUtils.requireEtudiantId();
        model.addAttribute("etudiant", etudiantService.obtenirParId(etudiantId));
        Optional<Stage> stage = stagePrincipal(etudiantId);
        model.addAttribute("stage", stage.orElse(null));
        stage.ifPresent(s -> {
            model.addAttribute("avancements", avancementService.obtenirTous().stream()
                    .filter(a -> Objects.equals(a.getStage().getId(), s.getId())).toList());
            model.addAttribute("livrables", livrableService.obtenirTous().stream()
                    .filter(l -> Objects.equals(l.getStage().getId(), s.getId())).toList());
            model.addAttribute("observations", observationService.obtenirToutes().stream()
                    .filter(o -> Objects.equals(o.getStage().getId(), s.getId())).toList());
        });
        return "etudiant/home";
    }

    private Optional<Stage> stagePrincipal(Long etudiantId) {
        List<Stage> stages = stageService.obtenirTous().stream()
                .filter(s -> Objects.equals(s.getEtudiant().getId(), etudiantId))
                .toList();
        return stages.stream()
                .filter(s -> s.getStatut() == StatutStage.EN_COURS)
                .findFirst()
                .or(() -> stages.stream().findFirst());
    }
}
