package tn.iit.gestionstages.service;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.repository.EtudiantRepository;

@Service
@Transactional(readOnly = true)
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;

    public EtudiantService(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }

    public List<Etudiant> obtenirTous() {
        return etudiantRepository.findAll();
    }

    public Etudiant obtenirParId(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable : " + id));
    }

    @Transactional
    public Etudiant creer(Etudiant etudiant) {
        verifierEtudiant(etudiant);
        verifierEmailUnique(etudiant.getEmail(), null);
        return etudiantRepository.save(etudiant);
    }

    @Transactional
    public Etudiant modifier(Long id, Etudiant etudiant) {
        verifierEtudiant(etudiant);
        Etudiant etudiantEnregistre = obtenirParId(id);
        verifierEmailUnique(etudiant.getEmail(), id);

        etudiantEnregistre.setNom(etudiant.getNom());
        etudiantEnregistre.setPrenom(etudiant.getPrenom());
        etudiantEnregistre.setEmail(etudiant.getEmail());

        return etudiantRepository.save(etudiantEnregistre);
    }

    @Transactional
    public void supprimer(Long id) {
        etudiantRepository.delete(obtenirParId(id));
    }

    private void verifierEtudiant(Etudiant etudiant) {
        if (etudiant == null) {
            throw new IllegalArgumentException("L'étudiant est obligatoire.");
        }
    }

    private void verifierEmailUnique(String email, Long identifiantIgnore) {
        boolean emailDejaUtilise = identifiantIgnore == null
                ? etudiantRepository.existsByEmail(email)
                : etudiantRepository.existsByEmailAndIdNot(email, identifiantIgnore);

        if (emailDejaUtilise) {
            throw new IllegalArgumentException("Cet email est déjà utilisé par un autre étudiant.");
        }
    }
}
