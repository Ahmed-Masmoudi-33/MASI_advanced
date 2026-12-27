package tn.iit.gestionstages.security;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import tn.iit.gestionstages.entity.CompteUtilisateur;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.FabriqueComptes;
import tn.iit.gestionstages.entity.FabriqueEntites;
import tn.iit.gestionstages.entity.RoleCompte;

public final class TestSecuritySupport {
    private TestSecuritySupport() {}

    public static void clear() {
        SecurityContextHolder.clearContext();
    }

    public static void asAdmin() {
        CompteUtilisateur compte = FabriqueComptes.creer("admin@test.local", "hash", RoleCompte.ADMIN, null, null);
        ReflectionTestUtils.setField(compte, "id", 1L);
        authentifier(compte);
    }

    public static void asEnseignant(Long enseignantId) {
        Enseignant enseignant = FabriqueEntites.enseignant("Ens", "Test", "ens@test.local");
        ReflectionTestUtils.setField(enseignant, "id", enseignantId);
        CompteUtilisateur compte = FabriqueComptes.creer("ens@test.local", "hash", RoleCompte.ENSEIGNANT, null, enseignant);
        ReflectionTestUtils.setField(compte, "id", 2L);
        authentifier(compte);
    }

    public static void asEtudiant(Long etudiantId) {
        Etudiant etudiant = FabriqueEntites.etudiant("Etu", "Test", "etu@test.local");
        ReflectionTestUtils.setField(etudiant, "id", etudiantId);
        CompteUtilisateur compte = FabriqueComptes.creer("etu@test.local", "hash", RoleCompte.ETUDIANT, etudiant, null);
        ReflectionTestUtils.setField(compte, "id", 3L);
        authentifier(compte);
    }

    private static void authentifier(CompteUtilisateur compte) {
        CompteDetails details = new CompteDetails(compte);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
