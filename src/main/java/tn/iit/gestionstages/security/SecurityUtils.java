package tn.iit.gestionstages.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import tn.iit.gestionstages.entity.RoleCompte;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static CompteDetails requireCompte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CompteDetails details)) {
            throw new AccessDeniedException("Authentification requise.");
        }
        return details;
    }

    public static boolean isAdmin() {
        return requireCompte().getRole() == RoleCompte.ADMIN;
    }

    public static Long requireEnseignantId() {
        CompteDetails details = requireCompte();
        if (details.getRole() != RoleCompte.ENSEIGNANT || details.getEnseignantId() == null) {
            throw new AccessDeniedException("Compte enseignant requis.");
        }
        return details.getEnseignantId();
    }

    public static Long requireEtudiantId() {
        CompteDetails details = requireCompte();
        if (details.getRole() != RoleCompte.ETUDIANT || details.getEtudiantId() == null) {
            throw new AccessDeniedException("Compte étudiant requis.");
        }
        return details.getEtudiantId();
    }
}
