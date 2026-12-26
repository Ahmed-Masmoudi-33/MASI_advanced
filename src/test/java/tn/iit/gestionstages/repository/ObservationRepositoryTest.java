package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Stage;

@DataJpaTest
class ObservationRepositoryTest {

    @Autowired
    private ObservationRepository observationRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreEtSupprimeUneObservationLieeAuStage() {
        Etudiant etudiant = entityManager.persist(DonneesTest.etudiant("observation-etudiant@example.test"));
        Enseignant enseignant = entityManager.persist(DonneesTest.enseignant("observation-enseignant@example.test"));
        Entreprise entreprise = entityManager.persist(DonneesTest.entreprise("observation-entreprise@example.test"));
        Stage stage = entityManager.persist(DonneesTest.stage(etudiant, enseignant, entreprise));
        Observation observation = observationRepository.save(DonneesTest.observation(stage));
        entityManager.flush();

        Observation rechargee = observationRepository.findById(observation.getId()).orElseThrow();
        assertThat(observationRepository.findAll()).contains(observation);
        assertThat(rechargee.getStage().getId()).isEqualTo(stage.getId());

        observationRepository.delete(observation);
        assertThat(observationRepository.findById(observation.getId())).isEmpty();
    }
}
