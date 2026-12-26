package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.iit.gestionstages.entity.Etudiant;

@DataJpaTest
class EtudiantRepositoryTest {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreRechercheListeEtSupprimeUnEtudiant() {
        Etudiant sauvegarde = etudiantRepository.save(DonneesTest.etudiant("etudiant@example.test"));
        entityManager.flush();

        assertThat(etudiantRepository.findById(sauvegarde.getId())).contains(sauvegarde);
        assertThat(etudiantRepository.findAll()).contains(sauvegarde);
        assertThat(etudiantRepository.existsByEmail("etudiant@example.test")).isTrue();
        assertThat(etudiantRepository.existsByEmailAndIdNot("etudiant@example.test", sauvegarde.getId())).isFalse();

        etudiantRepository.delete(sauvegarde);
        assertThat(etudiantRepository.findById(sauvegarde.getId())).isEmpty();
    }

    @Test
    void rechercheLesEmailsDejaUtilisesParUnAutreEtudiant() {
        Etudiant etudiant = etudiantRepository.save(DonneesTest.etudiant("unique@example.test"));

        assertThat(etudiantRepository.existsByEmail("unique@example.test")).isTrue();
        assertThat(etudiantRepository.existsByEmailAndIdNot("unique@example.test", -1L)).isTrue();
        assertThat(etudiantRepository.existsByEmailAndIdNot("unique@example.test", etudiant.getId())).isFalse();
    }
}
