package tn.iit.gestionstages.security;

import java.util.Objects;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import tn.iit.gestionstages.entity.RoleCompte;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.service.StageService;

@Component
public class AccesMetier {

    private final StageService stageService;

    public AccesMetier(StageService stageService) {
        this.stageService = stageService;
    }

    public void exigerAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new AccessDeniedException("Réservé à l'administrateur.");
        }
    }

    public Stage stageAccessible(Long stageId) {
        Stage stage = stageService.obtenirParId(stageId);
        CompteDetails compte = SecurityUtils.requireCompte();
        if (compte.getRole() == RoleCompte.ADMIN) {
            return stage;
        }
        if (compte.getRole() == RoleCompte.ENSEIGNANT
                && Objects.equals(stage.getEnseignant().getId(), compte.getEnseignantId())) {
            return stage;
        }
        if (compte.getRole() == RoleCompte.ETUDIANT
                && Objects.equals(stage.getEtudiant().getId(), compte.getEtudiantId())) {
            return stage;
        }
        throw new AccessDeniedException("Ce stage ne vous est pas accessible.");
    }

    public void exigerEnseignantDuStage(Long stageId) {
        Stage stage = stageService.obtenirParId(stageId);
        CompteDetails compte = SecurityUtils.requireCompte();
        if (compte.getRole() == RoleCompte.ADMIN) {
            return;
        }
        if (compte.getRole() == RoleCompte.ENSEIGNANT
                && Objects.equals(stage.getEnseignant().getId(), compte.getEnseignantId())) {
            return;
        }
        throw new AccessDeniedException("Action réservée à l'enseignant encadrant.");
    }

    public void exigerEtudiantDuStage(Long stageId) {
        Stage stage = stageService.obtenirParId(stageId);
        CompteDetails compte = SecurityUtils.requireCompte();
        if (compte.getRole() == RoleCompte.ADMIN) {
            return;
        }
        if (compte.getRole() == RoleCompte.ETUDIANT
                && Objects.equals(stage.getEtudiant().getId(), compte.getEtudiantId())) {
            return;
        }
        throw new AccessDeniedException("Action réservée à l'étudiant du stage.");
    }

    public Long filtreEnseignantOuNull() {
        CompteDetails compte = SecurityUtils.requireCompte();
        if (compte.getRole() == RoleCompte.ENSEIGNANT) {
            return compte.getEnseignantId();
        }
        if (compte.getRole() == RoleCompte.ADMIN) {
            return null;
        }
        throw new AccessDeniedException("Accès enseignant ou admin requis.");
    }

    public Long filtreEtudiantOuNull() {
        CompteDetails compte = SecurityUtils.requireCompte();
        if (compte.getRole() == RoleCompte.ETUDIANT) {
            return compte.getEtudiantId();
        }
        if (compte.getRole() == RoleCompte.ADMIN) {
            return null;
        }
        throw new AccessDeniedException("Accès étudiant ou admin requis.");
    }
}
