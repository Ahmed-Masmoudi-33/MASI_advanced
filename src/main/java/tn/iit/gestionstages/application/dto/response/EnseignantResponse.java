package tn.iit.gestionstages.application.dto.response;

import tn.iit.gestionstages.entity.Enseignant;

public record EnseignantResponse(Long id, String nom, String prenom, String email) {
    public static EnseignantResponse depuis(Enseignant entite) {
        return new EnseignantResponse(entite.getId(), entite.getNom(), entite.getPrenom(), entite.getEmail());
    }
}
