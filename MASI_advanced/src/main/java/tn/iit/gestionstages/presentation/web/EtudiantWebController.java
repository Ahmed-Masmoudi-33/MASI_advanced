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
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

@Controller
@RequestMapping("/etudiant")
public class EtudiantWebController {

    private final EtudiantService etudiantService;
    private final StageService stageService;
    public EtudiantWebController(EtudiantService etudiantService, StageService stageService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
    }

    @GetMapping
    public String home(Model model) {
        Long etudiantId = SecurityUtils.requireEtudiantId();
        model.addAttribute("etudiant", etudiantService.obtenirParId(etudiantId));
        Optional<Stage> stage = stagePrincipal(etudiantId);
        model.addAttribute("stage", stage.orElse(null));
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
