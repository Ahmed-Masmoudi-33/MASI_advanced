package tn.iit.gestionstages.service;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class LivrableService {

    private final LivrableRepository livrableRepository;
    private final StageRepository stageRepository;

    public LivrableService(LivrableRepository livrableRepository, StageRepository stageRepository) {
        this.livrableRepository = livrableRepository;
        this.stageRepository = stageRepository;
    }

    public List<Livrable> obtenirTous() {
        return livrableRepository.findAll();
    }

    public Livrable obtenirParId(Long id) {
        return livrableRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Livrable introuvable : " + id));
    }

    @Transactional
    public Livrable creer(Livrable livrable) {
        verifierLivrable(livrable);
        livrable.setStage(chargerStage(livrable.getStage()));
        return livrableRepository.save(livrable);
    }

    @Transactional
    public Livrable modifier(Long id, Livrable livrable) {
        verifierLivrable(livrable);
        Livrable livrableEnregistre = obtenirParId(id);
        Stage stage = chargerStage(livrable.getStage());

        livrableEnregistre.setTitre(livrable.getTitre());
        livrableEnregistre.setDescription(livrable.getDescription());
        livrableEnregistre.setLien(livrable.getLien());
        livrableEnregistre.setDateDepot(livrable.getDateDepot());
        livrableEnregistre.setStage(stage);
        return livrableRepository.save(livrableEnregistre);
    }

    @Transactional
    public Livrable enregistrer(Livrable livrable) {
        return livrableRepository.save(livrable);
    }

    @Transactional
    public void supprimer(Long id) {
        livrableRepository.delete(obtenirParId(id));
    }

    private void verifierLivrable(Livrable livrable) {
        if (livrable == null) {
            throw new IllegalArgumentException("Le livrable est obligatoire.");
        }
    }

    private Stage chargerStage(Stage stage) {
        if (stage == null || stage.getId() == null) {
            throw new EntityNotFoundException("Le stage associé au livrable est introuvable.");
        }
        return stageRepository.findById(stage.getId())
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stage.getId()));
    }
}
