package tn.iit.gestionstages.application.service;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.application.dto.request.ObservationRequest;
import tn.iit.gestionstages.application.dto.response.ObservationResponse;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.FabriqueSuivi;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.StageService;

/** Adaptateur DTO : les écritures restent dans le service métier existant. */
@Service
@Transactional(readOnly = true)
public class ObservationApiService {
    private final ObservationService metier;
    private final StageService stages;

    public ObservationApiService(ObservationService metier, StageService stages) {
        this.metier = metier;
        this.stages = stages;
    }

    public List<ObservationResponse> lister(Long stageId, Long etudiantId, Long enseignantId) {
        return metier.obtenirToutes().stream()
                .filter(item -> stageId == null || Objects.equals(item.getStage().getId(), stageId))
                .filter(item -> etudiantId == null || Objects.equals(item.getStage().getEtudiant().getId(), etudiantId))
                .filter(item -> enseignantId == null || Objects.equals(item.getStage().getEnseignant().getId(), enseignantId))
                .map(ObservationResponse::depuis)
                .toList();
    }

    public ObservationResponse consulter(Long id) {
        return ObservationResponse.depuis(metier.obtenirParId(id));
    }

    @Transactional
    public ObservationResponse creer(ObservationRequest request) {
        return ObservationResponse.depuis(metier.creer(construire(request)));
    }

    @Transactional
    public ObservationResponse modifier(Long id, ObservationRequest request) {
        return ObservationResponse.depuis(metier.modifier(id, construire(request)));
    }

    @Transactional
    public void supprimer(Long id) {
        metier.supprimer(id);
    }

    private Observation construire(ObservationRequest request) {
        return FabriqueSuivi.observation(stages.obtenirParId(request.stageId()),
                request.dateObservation(), request.contenu());
    }
}
