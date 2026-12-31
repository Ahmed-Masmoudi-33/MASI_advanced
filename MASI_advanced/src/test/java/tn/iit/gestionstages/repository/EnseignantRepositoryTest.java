package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.iit.gestionstages.entity.Enseignant;

@DataJpaTest
class EnseignantRepositoryTest {

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreRechercheListeEtSupprimeUnEnseignant() {
        Enseignant sauvegarde = enseignantRepository.save(DonneesTest.enseignant("enseignant@example.test"));
        entityManager.flush();

        assertThat(enseignantRepository.findById(sauvegarde.getId())).contains(sauvegarde);
        assertThat(enseignantRepository.findAll()).contains(sauvegarde);
        assertThat(enseignantRepository.existsByEmail("enseignant@example.test")).isTrue();
        assertThat(enseignantRepository.existsByEmailAndIdNot("enseignant@example.test", sauvegarde.getId())).isFalse();

        enseignantRepository.delete(sauvegarde);
        assertThat(enseignantRepository.findById(sauvegarde.getId())).isEmpty();
    }
}
