package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;

@DataJpaTest
class StageRepositoryTest {

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreStageAvecSesRelationsEtLeSupprime() {
        Etudiant etudiant = entityManager.persist(DonneesTest.etudiant("stage-etudiant@example.test"));
        Enseignant enseignant = entityManager.persist(DonneesTest.enseignant("stage-enseignant@example.test"));
        Entreprise entreprise = entityManager.persist(DonneesTest.entreprise("stage-entreprise@example.test"));
        Stage stage = stageRepository.save(DonneesTest.stage(etudiant, enseignant, entreprise));
        entityManager.flush();

        Stage recharge = stageRepository.findById(stage.getId()).orElseThrow();
        assertThat(stageRepository.findAll()).contains(stage);
        assertThat(recharge.getEtudiant().getId()).isEqualTo(etudiant.getId());
        assertThat(recharge.getEnseignant().getId()).isEqualTo(enseignant.getId());
        assertThat(recharge.getEntreprise().getId()).isEqualTo(entreprise.getId());

        stageRepository.delete(stage);
        assertThat(stageRepository.findById(stage.getId())).isEmpty();
    }

    @Test
    void rechercheStageEnCoursEtIgnoreLeStageIndique() {
        Etudiant etudiant = entityManager.persist(DonneesTest.etudiant("actif@example.test"));
        Enseignant enseignant = entityManager.persist(DonneesTest.enseignant("actif-enseignant@example.test"));
        Entreprise entreprise = entityManager.persist(DonneesTest.entreprise("actif-entreprise@example.test"));
        Stage stage = stageRepository.save(DonneesTest.stage(etudiant, enseignant, entreprise));
        entityManager.flush();

        assertThat(stageRepository.existsByEtudiant_IdAndStatut(etudiant.getId(), StatutStage.EN_COURS)).isTrue();
        assertThat(stageRepository.existsByEtudiant_IdAndStatutAndIdNot(
                etudiant.getId(), StatutStage.EN_COURS, stage.getId())).isFalse();
        assertThat(stageRepository.existsByEtudiant_IdAndStatutAndIdNot(
                etudiant.getId(), StatutStage.EN_COURS, -1L)).isTrue();
    }
}
