package tn.iit.gestionstages.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntrepriseRequest(
        @NotBlank(message = "Ce champ est obligatoire.") @Size(max = 255, message = "255 caractères maximum.") String nom,
        @NotBlank(message = "Ce champ est obligatoire.") @Size(max = 255, message = "255 caractères maximum.") String adresse,
        @NotBlank(message = "Ce champ est obligatoire.") @Size(max = 255, message = "255 caractères maximum.") String telephone,
        @NotBlank(message = "Ce champ est obligatoire.") @Email(message = "Adresse email invalide.") @Size(max = 255, message = "255 caractères maximum.") String email
) {}
