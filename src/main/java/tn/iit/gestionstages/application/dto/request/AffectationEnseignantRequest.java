package tn.iit.gestionstages.application.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AffectationEnseignantRequest(
        @NotNull(message = "L'enseignant est obligatoire.") @Positive Long enseignantId
) {}
