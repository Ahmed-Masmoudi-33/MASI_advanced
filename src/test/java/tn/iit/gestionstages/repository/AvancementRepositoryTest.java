package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutAvancement;

@DataJpaTest
class AvancementRepositoryTest {

    @Autowired
    private AvancementRepository avancementRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreEtSupprimeUnAvancementLieAuStage() {
        Etudiant etudiant = entityManager.persist(DonneesTest.etudiant("avancement-etudiant@example.test"));
        Enseignant enseignant = entityManager.persist(DonneesTest.enseignant("avancement-enseignant@example.test"));
        Entreprise entreprise = entityManager.persist(DonneesTest.entreprise("avancement-entreprise@example.test"));
        Stage stage = entityManager.persist(DonneesTest.stage(etudiant, enseignant, entreprise));
        Avancement avancement = avancementRepository.save(DonneesTest.avancement(stage));
        entityManager.flush();

        Avancement recharge = avancementRepository.findById(avancement.getId()).orElseThrow();
        assertThat(avancementRepository.findAll()).contains(avancement);
        assertThat(recharge.getStage().getId()).isEqualTo(stage.getId());
        assertThat(recharge.getStatut()).isEqualTo(StatutAvancement.EN_COURS);

        avancementRepository.delete(avancement);
        assertThat(avancementRepository.findById(avancement.getId())).isEmpty();
    }
}
