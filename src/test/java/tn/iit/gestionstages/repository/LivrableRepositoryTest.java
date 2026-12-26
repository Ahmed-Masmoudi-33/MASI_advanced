package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Stage;

@DataJpaTest
class LivrableRepositoryTest {

    @Autowired
    private LivrableRepository livrableRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreEtSupprimeUnLivrableLieAuStage() {
        Etudiant etudiant = entityManager.persist(DonneesTest.etudiant("livrable-etudiant@example.test"));
        Enseignant enseignant = entityManager.persist(DonneesTest.enseignant("livrable-enseignant@example.test"));
        Entreprise entreprise = entityManager.persist(DonneesTest.entreprise("livrable-entreprise@example.test"));
        Stage stage = entityManager.persist(DonneesTest.stage(etudiant, enseignant, entreprise));
        Livrable livrable = livrableRepository.save(DonneesTest.livrable(stage));
        entityManager.flush();

        Livrable recharge = livrableRepository.findById(livrable.getId()).orElseThrow();
        assertThat(livrableRepository.findAll()).contains(livrable);
        assertThat(recharge.getStage().getId()).isEqualTo(stage.getId());

        livrableRepository.delete(livrable);
        assertThat(livrableRepository.findById(livrable.getId())).isEmpty();
    }
}
