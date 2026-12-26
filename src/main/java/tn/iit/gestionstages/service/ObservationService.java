package tn.iit.gestionstages.service;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class ObservationService {

    private final ObservationRepository observationRepository;
    private final StageRepository stageRepository;

    public ObservationService(ObservationRepository observationRepository, StageRepository stageRepository) {
        this.observationRepository = observationRepository;
        this.stageRepository = stageRepository;
    }

    public List<Observation> obtenirToutes() {
        return observationRepository.findAll();
    }

    public Observation obtenirParId(Long id) {
        return observationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Observation introuvable : " + id));
    }

    @Transactional
    public Observation creer(Observation observation) {
        verifierObservation(observation);
        observation.setStage(chargerStage(observation.getStage()));
        return observationRepository.save(observation);
    }

    @Transactional
    public Observation modifier(Long id, Observation observation) {
        verifierObservation(observation);
        Observation observationEnregistree = obtenirParId(id);
        Stage stage = chargerStage(observation.getStage());

        observationEnregistree.setContenu(observation.getContenu());
        observationEnregistree.setDateObservation(observation.getDateObservation());
        observationEnregistree.setStage(stage);
        return observationRepository.save(observationEnregistree);
    }

    @Transactional
    public void supprimer(Long id) {
        observationRepository.delete(obtenirParId(id));
    }

    private void verifierObservation(Observation observation) {
        if (observation == null) {
            throw new IllegalArgumentException("L'observation est obligatoire.");
        }
    }

    private Stage chargerStage(Stage stage) {
        if (stage == null || stage.getId() == null) {
            throw new EntityNotFoundException("Le stage associé à l'observation est introuvable.");
        }
        return stageRepository.findById(stage.getId())
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stage.getId()));
    }
}
