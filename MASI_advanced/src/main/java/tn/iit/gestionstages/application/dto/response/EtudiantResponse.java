package tn.iit.gestionstages.application.dto.response;

import tn.iit.gestionstages.entity.Etudiant;

public record EtudiantResponse(Long id, String nom, String prenom, String email) {
    public static EtudiantResponse depuis(Etudiant entite) {
        return new EtudiantResponse(entite.getId(), entite.getNom(), entite.getPrenom(), entite.getEmail());
    }
}
