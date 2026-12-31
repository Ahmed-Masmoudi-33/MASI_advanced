package tn.iit.gestionstages.application.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ReunionRequest(
        @NotNull(message = "Le stage est obligatoire.") @Positive Long stageId,
        @NotNull(message = "La date est obligatoire.") LocalDateTime dateHeure,
        @Size(max = 255, message = "255 caractères maximum.") String compteRendu
) {}
