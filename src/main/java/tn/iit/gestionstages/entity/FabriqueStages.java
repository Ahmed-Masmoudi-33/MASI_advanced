package tn.iit.gestionstages.entity;

import java.time.LocalDate;

/** Utilise le constructeur protégé de Stage, sans modifier les entités existantes. */
public final class FabriqueStages {
    private FabriqueStages() {}

    public static Stage creer(String sujet, String description, String anneeUniversitaire,
                              LocalDate dateDebut, LocalDate dateFin, StatutStage statut,
                              Etudiant etudiant, Enseignant enseignant, Entreprise entreprise) {
        Stage stage = new Stage();
        stage.setSujet(sujet);
        stage.setDescription(description);
        stage.setAnneeUniversitaire(anneeUniversitaire);
        stage.setDateDebut(dateDebut);
        stage.setDateFin(dateFin);
        stage.setStatut(statut);
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        return stage;
    }
}
