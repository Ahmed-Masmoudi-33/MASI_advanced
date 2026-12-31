package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import tn.iit.gestionstages.entity.ReponseReunion;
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
    void enregistreLaReponseEtSaDate() {
        Etudiant etudiant = entityManager.persist(DonneesTest.etudiant("reponse-etudiant@example.test"));
        Enseignant enseignant = entityManager.persist(DonneesTest.enseignant("reponse-enseignant@example.test"));
        Entreprise entreprise = entityManager.persist(DonneesTest.entreprise("reponse-entreprise@example.test"));
        Stage stage = entityManager.persist(DonneesTest.stage(etudiant, enseignant, entreprise));
        Reunion reunion = reunionRepository.saveAndFlush(DonneesTest.reunion(stage));
        Long id = reunion.getId();
        entityManager.clear();

        Reunion verrouillee = reunionRepository.trouverPourModification(id).orElseThrow();
        assertThat(verrouillee.getReponseEtudiant()).isEqualTo(ReponseReunion.EN_ATTENTE);
        LocalDateTime date = LocalDateTime.of(2027, 3, 10, 12, 0);
        verrouillee.enregistrerReponse(ReponseReunion.REFUSEE, date);
        reunionRepository.saveAndFlush(verrouillee);
        entityManager.clear();

        Reunion rechargee = reunionRepository.findById(id).orElseThrow();
        assertThat(rechargee.getReponseEtudiant()).isEqualTo(ReponseReunion.REFUSEE);
        assertThat(rechargee.getDateReponseEtudiant()).isEqualTo(date);
    }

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
