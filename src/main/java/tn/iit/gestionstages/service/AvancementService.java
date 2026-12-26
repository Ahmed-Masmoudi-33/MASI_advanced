package tn.iit.gestionstages.service;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.repository.AvancementRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class AvancementService {

    private final AvancementRepository avancementRepository;
    private final StageRepository stageRepository;

    public AvancementService(AvancementRepository avancementRepository, StageRepository stageRepository) {
        this.avancementRepository = avancementRepository;
        this.stageRepository = stageRepository;
    }

    public List<Avancement> obtenirTous() {
        return avancementRepository.findAll();
    }

    public Avancement obtenirParId(Long id) {
        return avancementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Avancement introuvable : " + id));
    }

    @Transactional
    public Avancement creer(Avancement avancement) {
        verifierAvancement(avancement);
        avancement.setStage(chargerStage(avancement.getStage()));
        return avancementRepository.save(avancement);
    }

    @Transactional
    public Avancement modifier(Long id, Avancement avancement) {
        verifierAvancement(avancement);
        Avancement avancementEnregistre = obtenirParId(id);
        Stage stage = chargerStage(avancement.getStage());

        avancementEnregistre.setDescription(avancement.getDescription());
        avancementEnregistre.setDateDeclaration(avancement.getDateDeclaration());
        avancementEnregistre.setStatut(avancement.getStatut());
        avancementEnregistre.setStage(stage);
        return avancementRepository.save(avancementEnregistre);
    }

    @Transactional
    public void supprimer(Long id) {
        avancementRepository.delete(obtenirParId(id));
    }

    private void verifierAvancement(Avancement avancement) {
        if (avancement == null) {
            throw new IllegalArgumentException("L'avancement est obligatoire.");
        }
        if (avancement.getStatut() == null) {
            throw new IllegalArgumentException("Le statut de l'avancement est obligatoire.");
        }
    }

    private Stage chargerStage(Stage stage) {
        if (stage == null || stage.getId() == null) {
            throw new EntityNotFoundException("Le stage associé à l'avancement est introuvable.");
        }
        return stageRepository.findById(stage.getId())
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stage.getId()));
    }
}
