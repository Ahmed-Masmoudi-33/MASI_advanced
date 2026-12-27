package tn.iit.gestionstages.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import tn.iit.gestionstages.entity.StatutStage;

/** Les identifiants de relations remplacent les objets JPA dans le contrat HTTP. */
public record StageRequest(
        @NotBlank(message = "Le sujet est obligatoire.")
        @Size(max = 255) String sujet,
        @NotBlank(message = "La description est obligatoire.")
        @Size(max = 255) String description,
        @NotBlank(message = "L'année universitaire est obligatoire.")
        @Size(max = 255) String anneeUniversitaire,
        @NotNull(message = "La date de début est obligatoire.") LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire.") LocalDate dateFin,
        @NotNull(message = "Le statut est obligatoire.") StatutStage statut,
        @NotNull(message = "L'étudiant est obligatoire.") @Positive Long etudiantId,
        @NotNull(message = "L'enseignant est obligatoire.") @Positive Long enseignantId,
        @NotNull(message = "L'entreprise est obligatoire.") @Positive Long entrepriseId
) {}
