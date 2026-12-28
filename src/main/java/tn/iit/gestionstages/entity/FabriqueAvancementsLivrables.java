package tn.iit.gestionstages.entity;

import java.time.LocalDate;

/** Construction des entités existantes sans changer leurs constructeurs protégés. */
public final class FabriqueAvancementsLivrables {
    private FabriqueAvancementsLivrables() {}

    public static Avancement avancement(Stage stage, String description,
                                        LocalDate dateDeclaration, StatutAvancement statut) {
        Avancement entite = new Avancement();
        entite.setStage(stage);
        entite.setDescription(description);
        entite.setDateDeclaration(dateDeclaration);
        entite.setStatut(statut);
        return entite;
    }

    public static Livrable livrable(Stage stage, String titre, String description,
                                   String lien, LocalDate dateDepot) {
        Livrable entite = new Livrable();
        entite.setStage(stage);
        entite.setTitre(titre);
        entite.setDescription(description);
        entite.setLien(lien);
        entite.setDateDepot(dateDepot);
        entite.setStatut(StatutLivrable.EN_ATTENTE);
        return entite;
    }
}
