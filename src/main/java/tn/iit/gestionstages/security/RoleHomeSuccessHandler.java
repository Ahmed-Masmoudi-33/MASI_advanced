package tn.iit.gestionstages.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tn.iit.gestionstages.entity.RoleCompte;

@Component
public class RoleHomeSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        Object principal = authentication.getPrincipal();
        if (principal instanceof CompteDetails details) {
            response.sendRedirect(request.getContextPath() + homeFor(details.getRole()));
            return;
        }
        response.sendRedirect(request.getContextPath() + "/");
    }

    private String homeFor(RoleCompte role) {
        return switch (role) {
            case ADMIN -> "/admin";
            case ENSEIGNANT -> "/enseignant";
            case ETUDIANT -> "/etudiant";
        };
    }
}
