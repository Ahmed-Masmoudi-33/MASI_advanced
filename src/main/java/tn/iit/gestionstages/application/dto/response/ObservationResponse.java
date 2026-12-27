package tn.iit.gestionstages.application.dto.response;

import java.time.LocalDate;
import tn.iit.gestionstages.entity.Observation;

public record ObservationResponse(Long id, Long stageId, LocalDate dateObservation, String contenu) {
    public static ObservationResponse depuis(Observation entite) {
        return new ObservationResponse(entite.getId(), entite.getStage().getId(),
                entite.getDateObservation(), entite.getContenu());
    }
}
