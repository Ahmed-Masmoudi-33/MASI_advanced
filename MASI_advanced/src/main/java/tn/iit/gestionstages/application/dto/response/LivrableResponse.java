package tn.iit.gestionstages.application.dto.response;

import java.time.LocalDate;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.StatutLivrable;

public record LivrableResponse(Long id, Long stageId, String titre, String description,
                               String lien, LocalDate dateDepot, StatutLivrable statut) {
    public static LivrableResponse depuis(Livrable entite) {
        return new LivrableResponse(entite.getId(), entite.getStage().getId(),
                entite.getTitre(), entite.getDescription(), entite.getLien(), entite.getDateDepot(),
                entite.getStatut());
    }
}
