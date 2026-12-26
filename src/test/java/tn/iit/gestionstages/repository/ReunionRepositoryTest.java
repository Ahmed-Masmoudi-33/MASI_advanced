package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;

@DataJpaTest
class ReunionRepositoryTest {

    @Autowired
    private ReunionRepository reunionRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreEtSupprimeUneReunionLieeAuStage() {
        Etudiant etudiant = entityManager.persist(DonneesTest.etudiant("reunion-etudiant@example.test"));
        Enseignant enseignant = entityManager.persist(DonneesTest.enseignant("reunion-enseignant@example.test"));
        Entreprise entreprise = entityManager.persist(DonneesTest.entreprise("reunion-entreprise@example.test"));
        Stage stage = entityManager.persist(DonneesTest.stage(etudiant, enseignant, entreprise));
        Reunion reunion = reunionRepository.save(DonneesTest.reunion(stage));
        entityManager.flush();

        Reunion rechargee = reunionRepository.findById(reunion.getId()).orElseThrow();
        assertThat(reunionRepository.findAll()).contains(reunion);
        assertThat(rechargee.getStage().getId()).isEqualTo(stage.getId());

        reunionRepository.delete(reunion);
        assertThat(reunionRepository.findById(reunion.getId())).isEmpty();
    }
}
