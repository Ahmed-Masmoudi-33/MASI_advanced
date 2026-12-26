package tn.iit.gestionstages.service;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class ReunionService {

    private final ReunionRepository reunionRepository;
    private final StageRepository stageRepository;

    public ReunionService(ReunionRepository reunionRepository, StageRepository stageRepository) {
        this.reunionRepository = reunionRepository;
        this.stageRepository = stageRepository;
    }

    public List<Reunion> obtenirToutes() {
        return reunionRepository.findAll();
    }

    public Reunion obtenirParId(Long id) {
        return reunionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Réunion introuvable : " + id));
    }

    @Transactional
    public Reunion creer(Reunion reunion) {
        verifierReunion(reunion);
        reunion.setStage(chargerStage(reunion.getStage()));
        return reunionRepository.save(reunion);
    }

    @Transactional
    public Reunion modifier(Long id, Reunion reunion) {
        verifierReunion(reunion);
        Reunion reunionEnregistree = obtenirParId(id);
        Stage stage = chargerStage(reunion.getStage());

        reunionEnregistree.setDateHeure(reunion.getDateHeure());
        reunionEnregistree.setCompteRendu(reunion.getCompteRendu());
        reunionEnregistree.setStage(stage);
        return reunionRepository.save(reunionEnregistree);
    }

    @Transactional
    public void supprimer(Long id) {
        reunionRepository.delete(obtenirParId(id));
    }

    private void verifierReunion(Reunion reunion) {
        if (reunion == null) {
            throw new IllegalArgumentException("La réunion est obligatoire.");
        }
        if (reunion.getDateHeure() == null) {
            throw new IllegalArgumentException("La date et l'heure de la réunion sont obligatoires.");
        }
    }

    private Stage chargerStage(Stage stage) {
        if (stage == null || stage.getId() == null) {
            throw new EntityNotFoundException("Le stage associé à la réunion est introuvable.");
        }
        return stageRepository.findById(stage.getId())
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stage.getId()));
    }
}
