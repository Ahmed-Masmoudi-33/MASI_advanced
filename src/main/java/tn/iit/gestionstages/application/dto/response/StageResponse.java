package tn.iit.gestionstages.application.dto.response;

import java.time.LocalDate;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;

/** Aucun graphe JPA ni liste de réunions, observations, avancements ou livrables. */
public record StageResponse(
        Long id, String sujet, String description, String anneeUniversitaire,
        LocalDate dateDebut, LocalDate dateFin, StatutStage statut,
        EtudiantResponse etudiant, EnseignantResponse enseignant, EntrepriseResponse entreprise
) {
    public static StageResponse depuis(Stage stage) {
        return new StageResponse(stage.getId(), stage.getSujet(), stage.getDescription(),
                stage.getAnneeUniversitaire(), stage.getDateDebut(), stage.getDateFin(),
                stage.getStatut(), EtudiantResponse.depuis(stage.getEtudiant()),
                EnseignantResponse.depuis(stage.getEnseignant()),
                EntrepriseResponse.depuis(stage.getEntreprise()));
    }
}
