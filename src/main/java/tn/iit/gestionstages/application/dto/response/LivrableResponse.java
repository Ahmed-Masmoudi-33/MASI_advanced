package tn.iit.gestionstages.application.dto.response;

import java.time.LocalDate;
import tn.iit.gestionstages.entity.Livrable;

public record LivrableResponse(Long id, Long stageId, String titre, String description,
                               String lien, LocalDate dateDepot) {
    public static LivrableResponse depuis(Livrable entite) {
        return new LivrableResponse(entite.getId(), entite.getStage().getId(),
                entite.getTitre(), entite.getDescription(), entite.getLien(), entite.getDateDepot());
    }
}
