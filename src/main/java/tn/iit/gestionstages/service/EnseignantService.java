package tn.iit.gestionstages.service;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.repository.EnseignantRepository;

@Service
@Transactional(readOnly = true)
public class EnseignantService {

    private final EnseignantRepository enseignantRepository;

    public EnseignantService(EnseignantRepository enseignantRepository) {
        this.enseignantRepository = enseignantRepository;
    }

    public List<Enseignant> obtenirTous() {
        return enseignantRepository.findAll();
    }

    public Enseignant obtenirParId(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Enseignant introuvable : " + id));
    }

    @Transactional
    public Enseignant creer(Enseignant enseignant) {
        verifierEnseignant(enseignant);
        verifierEmailUnique(enseignant.getEmail(), null);
        return enseignantRepository.save(enseignant);
    }

    @Transactional
    public Enseignant modifier(Long id, Enseignant enseignant) {
        verifierEnseignant(enseignant);
        Enseignant enseignantEnregistre = obtenirParId(id);
        verifierEmailUnique(enseignant.getEmail(), id);

        enseignantEnregistre.setNom(enseignant.getNom());
        enseignantEnregistre.setPrenom(enseignant.getPrenom());
        enseignantEnregistre.setEmail(enseignant.getEmail());

        return enseignantRepository.save(enseignantEnregistre);
    }

    @Transactional
    public void supprimer(Long id) {
        enseignantRepository.delete(obtenirParId(id));
    }

    private void verifierEnseignant(Enseignant enseignant) {
        if (enseignant == null) {
            throw new IllegalArgumentException("L'enseignant est obligatoire.");
        }
    }

    private void verifierEmailUnique(String email, Long identifiantIgnore) {
        boolean emailDejaUtilise = identifiantIgnore == null
                ? enseignantRepository.existsByEmail(email)
                : enseignantRepository.existsByEmailAndIdNot(email, identifiantIgnore);

        if (emailDejaUtilise) {
            throw new IllegalArgumentException("Cet email est déjà utilisé par un autre enseignant.");
        }
    }
}
