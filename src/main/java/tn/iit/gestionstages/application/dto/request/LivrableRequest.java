package tn.iit.gestionstages.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record LivrableRequest(
        @NotNull(message = "Le stage est obligatoire.") @Positive Long stageId,
        @NotBlank(message = "Le titre est obligatoire.")
        @Size(max = 255, message = "255 caractères maximum.") String titre,
        @Size(max = 255, message = "255 caractères maximum.") String description,
        @NotBlank(message = "Le lien est obligatoire.")
        @Pattern(regexp = "^https?://\\S+$", message = "Le lien doit commencer par http:// ou https://.")
        @Size(max = 255, message = "255 caractères maximum.") String lien,
        @NotNull(message = "La date de dépôt est obligatoire.") LocalDate dateDepot
) {}
