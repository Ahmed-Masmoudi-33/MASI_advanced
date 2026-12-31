package tn.iit.gestionstages.application.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import tn.iit.gestionstages.entity.ReponseReunion;

/** La date reçue lors de l'affichage évite de répondre à un créneau qui a été modifié. */
public record ReponseReunionRequest(
        @NotNull(message = "La réponse est obligatoire.") ReponseReunion reponse,
        @NotNull(message = "Le créneau de la réunion est obligatoire.") LocalDateTime dateHeure
) {}
