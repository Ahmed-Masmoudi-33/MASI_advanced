package tn.iit.gestionstages.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.repository.CompteUtilisateurRepository;

@Service
public class CompteUserDetailsService implements UserDetailsService {

    private final CompteUtilisateurRepository repository;

    public CompteUserDetailsService(CompteUtilisateurRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repository.findByEmailIgnoreCase(username)
                .map(CompteDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable : " + username));
    }
}
