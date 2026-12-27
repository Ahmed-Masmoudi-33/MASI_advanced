package tn.iit.gestionstages.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import tn.iit.gestionstages.entity.StatutAvancement;

public record AvancementRequest(
        @NotNull(message = "Le stage est obligatoire.") @Positive Long stageId,
        @NotBlank(message = "La description est obligatoire.")
        @Size(max = 255, message = "255 caractères maximum.") String description,
        @NotNull(message = "La date de déclaration est obligatoire.") LocalDate dateDeclaration,
        @NotNull(message = "Le statut est obligatoire.") StatutAvancement statut
) {}
