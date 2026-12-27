package tn.iit.gestionstages.security;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import tn.iit.gestionstages.entity.CompteUtilisateur;
import tn.iit.gestionstages.entity.RoleCompte;

public class CompteDetails implements UserDetails {

    private final Long compteId;
    private final String email;
    private final String password;
    private final RoleCompte role;
    private final Long etudiantId;
    private final Long enseignantId;

    public CompteDetails(CompteUtilisateur compte) {
        this.compteId = compte.getId();
        this.email = compte.getEmail();
        this.password = compte.getMotDePasse();
        this.role = compte.getRole();
        this.etudiantId = compte.getEtudiant() != null ? compte.getEtudiant().getId() : null;
        this.enseignantId = compte.getEnseignant() != null ? compte.getEnseignant().getId() : null;
    }

    public Long getCompteId() {
        return compteId;
    }

    public RoleCompte getRole() {
        return role;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public Long getEnseignantId() {
        return enseignantId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
