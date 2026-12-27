package tn.iit.gestionstages.application.dto.response;

import java.time.LocalDate;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.StatutAvancement;

public record AvancementResponse(Long id, Long stageId, String description,
                                 LocalDate dateDeclaration, StatutAvancement statut) {
    public static AvancementResponse depuis(Avancement entite) {
        return new AvancementResponse(entite.getId(), entite.getStage().getId(),
                entite.getDescription(), entite.getDateDeclaration(), entite.getStatut());
    }
}
