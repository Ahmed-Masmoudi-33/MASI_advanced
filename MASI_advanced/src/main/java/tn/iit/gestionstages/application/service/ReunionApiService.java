package tn.iit.gestionstages.application.service;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.application.dto.request.ReunionRequest;
import tn.iit.gestionstages.application.dto.request.ReponseReunionRequest;
import tn.iit.gestionstages.application.dto.response.ReunionResponse;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.FabriqueSuivi;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/** Adaptateur DTO : les écritures restent dans le service métier existant. */
@Service
@Transactional(readOnly = true)
public class ReunionApiService {
    private final ReunionService metier;
    private final StageService stages;

    public ReunionApiService(ReunionService metier, StageService stages) {
        this.metier = metier;
        this.stages = stages;
    }

    public List<ReunionResponse> lister(Long stageId, Long etudiantId, Long enseignantId) {
        return metier.obtenirToutes().stream()
                .filter(item -> stageId == null || Objects.equals(item.getStage().getId(), stageId))
                .filter(item -> etudiantId == null || Objects.equals(item.getStage().getEtudiant().getId(), etudiantId))
                .filter(item -> enseignantId == null || Objects.equals(item.getStage().getEnseignant().getId(), enseignantId))
                .map(ReunionResponse::depuis)
                .toList();
    }

    public ReunionResponse consulter(Long id) {
        return ReunionResponse.depuis(metier.obtenirParId(id));
    }

    @Transactional
    public ReunionResponse creer(ReunionRequest request) {
        return ReunionResponse.depuis(metier.creer(construire(request)));
    }

    @Transactional
    public ReunionResponse modifier(Long id, ReunionRequest request) {
        return ReunionResponse.depuis(metier.modifier(id, construire(request)));
    }

    @Transactional
    public ReunionResponse repondre(Long id, Long etudiantId, ReponseReunionRequest request) {
        return ReunionResponse.depuis(metier.repondre(id, etudiantId, request.reponse(), request.dateHeure()));
    }

    @Transactional
    public void supprimer(Long id) {
        metier.supprimer(id);
    }

    private Reunion construire(ReunionRequest request) {
        return FabriqueSuivi.reunion(stages.obtenirParId(request.stageId()),
                request.dateHeure(), request.compteRendu());
    }
}
