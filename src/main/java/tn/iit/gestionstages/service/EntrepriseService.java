package tn.iit.gestionstages.service;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.repository.EntrepriseRepository;

@Service
@Transactional(readOnly = true)
public class EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;

    public EntrepriseService(EntrepriseRepository entrepriseRepository) {
        this.entrepriseRepository = entrepriseRepository;
    }

    public List<Entreprise> obtenirToutes() {
        return entrepriseRepository.findAll();
    }

    public Entreprise obtenirParId(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Entreprise introuvable : " + id));
    }

    @Transactional
    public Entreprise creer(Entreprise entreprise) {
        verifierEntreprise(entreprise);
        verifierEmailUnique(entreprise.getEmail(), null);
        return entrepriseRepository.save(entreprise);
    }

    @Transactional
    public Entreprise modifier(Long id, Entreprise entreprise) {
        verifierEntreprise(entreprise);
        Entreprise entrepriseEnregistree = obtenirParId(id);
        verifierEmailUnique(entreprise.getEmail(), id);

        entrepriseEnregistree.setNom(entreprise.getNom());
        entrepriseEnregistree.setAdresse(entreprise.getAdresse());
        entrepriseEnregistree.setTelephone(entreprise.getTelephone());
        entrepriseEnregistree.setEmail(entreprise.getEmail());

        return entrepriseRepository.save(entrepriseEnregistree);
    }

    @Transactional
    public void supprimer(Long id) {
        entrepriseRepository.delete(obtenirParId(id));
    }

    private void verifierEntreprise(Entreprise entreprise) {
        if (entreprise == null) {
            throw new IllegalArgumentException("L'entreprise est obligatoire.");
        }
    }

    private void verifierEmailUnique(String email, Long identifiantIgnore) {
        boolean emailDejaUtilise = identifiantIgnore == null
                ? entrepriseRepository.existsByEmail(email)
                : entrepriseRepository.existsByEmailAndIdNot(email, identifiantIgnore);

        if (emailDejaUtilise) {
            throw new IllegalArgumentException("Cet email est déjà utilisé par une autre entreprise.");
        }
    }
}
