package tn.iit.gestionstages.application.dto.response;

import java.time.LocalDateTime;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.ReponseReunion;

public record ReunionResponse(Long id, Long stageId, LocalDateTime dateHeure, String compteRendu,
                              String sujetStage, ReponseReunion reponseEtudiant,
                              LocalDateTime dateReponseEtudiant) {
    public static ReunionResponse depuis(Reunion entite) {
        return new ReunionResponse(entite.getId(), entite.getStage().getId(),
                entite.getDateHeure(), entite.getCompteRendu(), entite.getStage().getSujet(),
                entite.getReponseEtudiant(), entite.getDateReponseEtudiant());
    }
}
