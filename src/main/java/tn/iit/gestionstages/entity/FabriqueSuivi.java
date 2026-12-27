package tn.iit.gestionstages.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Construction des entités de suivi sans changer leurs constructeurs JPA protégés. */
public final class FabriqueSuivi {
    private FabriqueSuivi() {}

    public static Reunion reunion(Stage stage, LocalDateTime dateHeure, String compteRendu) {
        Reunion entite = new Reunion();
        entite.setStage(stage);
        entite.setDateHeure(dateHeure);
        entite.setCompteRendu(compteRendu);
        return entite;
    }

    public static Observation observation(Stage stage, LocalDate dateObservation, String contenu) {
        Observation entite = new Observation();
        entite.setStage(stage);
        entite.setDateObservation(dateObservation);
        entite.setContenu(contenu);
        return entite;
    }
}
