package tn.iit.gestionstages.entity;

public final class FabriqueComptes {
    private FabriqueComptes() {}

    public static CompteUtilisateur creer(
            String email,
            String motDePasseHash,
            RoleCompte role,
            Etudiant etudiant,
            Enseignant enseignant) {
        CompteUtilisateur compte = new CompteUtilisateur();
        compte.setEmail(email);
        compte.setMotDePasse(motDePasseHash);
        compte.setRole(role);
        compte.setEtudiant(etudiant);
        compte.setEnseignant(enseignant);
        return compte;
    }
}
