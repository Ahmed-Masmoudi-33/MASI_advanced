package tn.iit.gestionstages.application.service;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.application.dto.request.LivrableRequest;
import tn.iit.gestionstages.application.dto.response.LivrableResponse;
import tn.iit.gestionstages.entity.FabriqueAvancementsLivrables;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.StatutLivrable;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.StageService;

@Service
@Transactional(readOnly = true)
public class LivrableApiService {
    private final LivrableService metier;
    private final StageService stages;

    public LivrableApiService(LivrableService metier, StageService stages) {
        this.metier = metier;
        this.stages = stages;
    }

    public List<LivrableResponse> lister(Long stageId, Long etudiantId, Long enseignantId) {
        return metier.obtenirTous().stream()
                .filter(item -> stageId == null || Objects.equals(item.getStage().getId(), stageId))
                .filter(item -> etudiantId == null || Objects.equals(item.getStage().getEtudiant().getId(), etudiantId))
                .filter(item -> enseignantId == null || Objects.equals(item.getStage().getEnseignant().getId(), enseignantId))
                .map(LivrableResponse::depuis)
                .toList();
    }

    public LivrableResponse consulter(Long id) {
        return LivrableResponse.depuis(metier.obtenirParId(id));
    }

    @Transactional
    public LivrableResponse creer(LivrableRequest request) {
        return LivrableResponse.depuis(metier.creer(construire(request)));
    }

    @Transactional
    public LivrableResponse modifier(Long id, LivrableRequest request) {
        Livrable existant = metier.obtenirParId(id);
        verifierNonValide(existant);
        return LivrableResponse.depuis(metier.modifier(id, construire(request)));
    }

    @Transactional
    public LivrableResponse valider(Long id) {
        Livrable existant = metier.obtenirParId(id);
        if (existant.getStatut() == StatutLivrable.VALIDE) {
            return LivrableResponse.depuis(existant);
        }
        existant.setStatut(StatutLivrable.VALIDE);
        return LivrableResponse.depuis(metier.enregistrer(existant));
    }

    @Transactional
    public void supprimer(Long id) {
        Livrable existant = metier.obtenirParId(id);
        verifierNonValide(existant);
        metier.supprimer(id);
    }

    private Livrable construire(LivrableRequest request) {
        return FabriqueAvancementsLivrables.livrable(stages.obtenirParId(request.stageId()),
                request.titre(), request.description(), request.lien(), request.dateDepot());
    }

    private void verifierNonValide(Livrable existant) {
        if (existant.getStatut() == StatutLivrable.VALIDE) {
            throw new IllegalStateException("Un livrable validé ne peut plus être modifié ou supprimé.");
        }
    }
}
