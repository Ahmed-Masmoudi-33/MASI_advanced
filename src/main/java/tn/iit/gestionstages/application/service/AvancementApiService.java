package tn.iit.gestionstages.application.service;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.application.dto.request.AvancementRequest;
import tn.iit.gestionstages.application.dto.response.AvancementResponse;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.FabriqueAvancementsLivrables;
import tn.iit.gestionstages.entity.StatutAvancement;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.StageService;

/**
 * Convention de démonstration : TERMINE représente une progression validée.
 * Pas de contrôle d'identité/autorisation. L'API d'écriture réutilise le service métier.
 */
@Service
@Transactional(readOnly = true)
public class AvancementApiService {
    private final AvancementService metier;
    private final StageService stages;

    public AvancementApiService(AvancementService metier, StageService stages) {
        this.metier = metier;
        this.stages = stages;
    }

    public List<AvancementResponse> lister(Long stageId, Long etudiantId, Long enseignantId,
                                          StatutAvancement statut) {
        return metier.obtenirTous().stream()
                .filter(item -> stageId == null || Objects.equals(item.getStage().getId(), stageId))
                .filter(item -> etudiantId == null || Objects.equals(item.getStage().getEtudiant().getId(), etudiantId))
                .filter(item -> enseignantId == null || Objects.equals(item.getStage().getEnseignant().getId(), enseignantId))
                .filter(item -> statut == null || item.getStatut() == statut)
                .map(AvancementResponse::depuis)
                .toList();
    }

    public AvancementResponse consulter(Long id) {
        return AvancementResponse.depuis(metier.obtenirParId(id));
    }

    @Transactional
    public AvancementResponse creer(AvancementRequest request) {
        verifierStatutDeclaration(request.statut());
        return AvancementResponse.depuis(metier.creer(construire(request)));
    }

    @Transactional
    public AvancementResponse modifier(Long id, AvancementRequest request) {
        Avancement existant = metier.obtenirParId(id);
        verifierNonValide(existant);
        verifierStatutDeclaration(request.statut());
        return AvancementResponse.depuis(metier.modifier(id, construire(request)));
    }

    @Transactional
    public AvancementResponse valider(Long id) {
        Avancement existant = metier.obtenirParId(id);
        // Validation idempotente ; préserver stage, description et date de déclaration.
        if (existant.getStatut() == StatutAvancement.TERMINE) {
            return AvancementResponse.depuis(existant);
        }
        Avancement validation = FabriqueAvancementsLivrables.avancement(
                existant.getStage(), existant.getDescription(), existant.getDateDeclaration(),
                StatutAvancement.TERMINE);
        return AvancementResponse.depuis(metier.modifier(id, validation));
    }

    @Transactional
    public void supprimer(Long id) {
        verifierNonValide(metier.obtenirParId(id));
        metier.supprimer(id);
    }

    private void verifierNonValide(Avancement existant) {
        if (existant.getStatut() == StatutAvancement.TERMINE) {
            throw new IllegalStateException("Un avancement validé ne peut plus être modifié ou supprimé.");
        }
    }

    private void verifierStatutDeclaration(StatutAvancement statut) {
        if (statut == StatutAvancement.TERMINE) {
            throw new IllegalArgumentException("Utiliser l'endpoint de validation pour terminer un avancement.");
        }
    }

    private Avancement construire(AvancementRequest request) {
        return FabriqueAvancementsLivrables.avancement(stages.obtenirParId(request.stageId()),
                request.description(), request.dateDeclaration(), request.statut());
    }
}
