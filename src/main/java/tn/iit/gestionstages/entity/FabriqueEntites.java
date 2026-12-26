package tn.iit.gestionstages.entity;

/**
 * Crée des entités à partir de valeurs simples sans exposer les constructeurs JPA
 * protégés ni introduire une dépendance vers les DTO dans la couche persistance.
 */
public final class FabriqueEntites {
    private FabriqueEntites() {}

    public static Etudiant etudiant(String nom, String prenom, String email) {
        Etudiant entite = new Etudiant();
        entite.setNom(nom);
        entite.setPrenom(prenom);
        entite.setEmail(email);
        return entite;
    }

    public static Enseignant enseignant(String nom, String prenom, String email) {
        Enseignant entite = new Enseignant();
        entite.setNom(nom);
        entite.setPrenom(prenom);
        entite.setEmail(email);
        return entite;
    }

    public static Entreprise entreprise(String nom, String adresse, String telephone, String email) {
        Entreprise entite = new Entreprise();
        entite.setNom(nom);
        entite.setAdresse(adresse);
        entite.setTelephone(telephone);
        entite.setEmail(email);
        return entite;
    }
}
