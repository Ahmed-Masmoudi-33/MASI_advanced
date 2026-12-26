package tn.iit.gestionstages.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ObservationRequest(
        @NotNull(message = "Le stage est obligatoire.") @Positive Long stageId,
        @NotNull(message = "La date est obligatoire.") LocalDate dateObservation,
        @NotBlank(message = "Le contenu est obligatoire.") @Size(max = 255, message = "255 caractères maximum.") String contenu
) {}
