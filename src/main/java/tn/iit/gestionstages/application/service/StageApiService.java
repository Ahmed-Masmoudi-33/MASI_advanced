package tn.iit.gestionstages.application.service;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.application.dto.request.StageRequest;
import tn.iit.gestionstages.application.dto.response.StageResponse;
import tn.iit.gestionstages.entity.FabriqueStages;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

/**
 * Adaptateur applicatif pour l'API : conversion DTO, consultation et affectation.
 * Toutes les écritures et règles métier restent dans StageService (étudiant 3).
 */
@Service
@Transactional(readOnly = true)
public class StageApiService {
    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;

    public StageApiService(StageService stageService, EtudiantService etudiantService,
                            EnseignantService enseignantService, EntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
    }

    public List<StageResponse> lister(Long etudiantId, Long enseignantId, Long entrepriseId,
                                      StatutStage statut) {
        // Réutilise la méthode de consultation existante. Filtres cumulables (ET).
        // Pour un volume important, transférer les filtres vers une requête SQL/JPA dédiée.
        return stageService.obtenirTous().stream()
                .filter(stage -> etudiantId == null || Objects.equals(stage.getEtudiant().getId(), etudiantId))
                .filter(stage -> enseignantId == null || Objects.equals(stage.getEnseignant().getId(), enseignantId))
                .filter(stage -> entrepriseId == null || Objects.equals(stage.getEntreprise().getId(), entrepriseId))
                .filter(stage -> statut == null || stage.getStatut() == statut)
                .map(StageResponse::depuis)
                .toList();
    }

    public StageResponse consulter(Long id) {
        return StageResponse.depuis(stageService.obtenirParId(id));
    }

    @Transactional
    public StageResponse creer(StageRequest request) {
        return StageResponse.depuis(stageService.creer(construire(request)));
    }

    @Transactional
    public StageResponse modifier(Long id, StageRequest request) {
        return StageResponse.depuis(stageService.modifier(id, construire(request)));
    }

    @Transactional
    public StageResponse affecterEnseignant(Long id, Long enseignantId) {
        Stage existant = stageService.obtenirParId(id);
        // Construire une nouvelle demande, sans modifier directement l'entité gérée par JPA.
        // Ainsi StageService.modifier effectue les mêmes vérifications métier qu'un PUT.
        Stage modification = FabriqueStages.creer(existant.getSujet(), existant.getDescription(),
                existant.getAnneeUniversitaire(), existant.getDateDebut(), existant.getDateFin(),
                existant.getStatut(), existant.getEtudiant(), enseignantService.obtenirParId(enseignantId),
                existant.getEntreprise());
        return StageResponse.depuis(stageService.modifier(id, modification));
    }

    @Transactional
    public void supprimer(Long id) {
        stageService.supprimer(id);
    }

    private Stage construire(StageRequest request) {
        return FabriqueStages.creer(request.sujet(), request.description(), request.anneeUniversitaire(),
                request.dateDebut(), request.dateFin(), request.statut(),
                etudiantService.obtenirParId(request.etudiantId()),
                enseignantService.obtenirParId(request.enseignantId()),
                entrepriseService.obtenirParId(request.entrepriseId()));
    }
}
