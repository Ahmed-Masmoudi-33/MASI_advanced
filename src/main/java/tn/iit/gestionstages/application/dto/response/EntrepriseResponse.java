package tn.iit.gestionstages.application.dto.response;

import tn.iit.gestionstages.entity.Entreprise;

public record EntrepriseResponse(Long id, String nom, String adresse, String telephone, String email) {
    public static EntrepriseResponse depuis(Entreprise entite) {
        return new EntrepriseResponse(entite.getId(), entite.getNom(), entite.getAdresse(), entite.getTelephone(), entite.getEmail());
    }
}
