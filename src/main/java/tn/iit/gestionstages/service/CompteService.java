package tn.iit.gestionstages.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.CompteUtilisateur;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.FabriqueComptes;
import tn.iit.gestionstages.entity.RoleCompte;
import tn.iit.gestionstages.repository.CompteUtilisateurRepository;

@Service
@Transactional(readOnly = true)
public class CompteService {

    public static final String MOT_DE_PASSE_DEFAUT = "ChangeMe123!";

    private final CompteUtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;

    public CompteService(CompteUtilisateurRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CompteUtilisateur creerPourEtudiant(Etudiant etudiant, String motDePasseClair) {
        verifierEmailLibre(etudiant.getEmail());
        return repository.save(FabriqueComptes.creer(
                etudiant.getEmail(),
                passwordEncoder.encode(motDePasseClair),
                RoleCompte.ETUDIANT,
                etudiant,
                null));
    }

    @Transactional
    public CompteUtilisateur creerPourEnseignant(Enseignant enseignant, String motDePasseClair) {
        verifierEmailLibre(enseignant.getEmail());
        return repository.save(FabriqueComptes.creer(
                enseignant.getEmail(),
                passwordEncoder.encode(motDePasseClair),
                RoleCompte.ENSEIGNANT,
                null,
                enseignant));
    }

    @Transactional
    public CompteUtilisateur creerAdmin(String email, String motDePasseClair) {
        verifierEmailLibre(email);
        return repository.save(FabriqueComptes.creer(
                email,
                passwordEncoder.encode(motDePasseClair),
                RoleCompte.ADMIN,
                null,
                null));
    }

    public boolean existeParEmail(String email) {
        return repository.existsByEmailIgnoreCase(email);
    }

    private void verifierEmailLibre(String email) {
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Un compte existe déjà pour cet email.");
        }
    }
}
