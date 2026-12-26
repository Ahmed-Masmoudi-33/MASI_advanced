package tn.iit.gestionstages.application.dto.response;

import java.time.LocalDateTime;
import tn.iit.gestionstages.entity.Reunion;

public record ReunionResponse(Long id, Long stageId, LocalDateTime dateHeure, String compteRendu) {
    public static ReunionResponse depuis(Reunion entite) {
        return new ReunionResponse(entite.getId(), entite.getStage().getId(),
                entite.getDateHeure(), entite.getCompteRendu());
    }
}
