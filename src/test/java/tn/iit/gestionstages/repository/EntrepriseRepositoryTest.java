package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.iit.gestionstages.entity.Entreprise;

@DataJpaTest
class EntrepriseRepositoryTest {

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreRechercheListeEtSupprimeUneEntreprise() {
        Entreprise sauvegardee = entrepriseRepository.save(DonneesTest.entreprise("contact@example.test"));
        entityManager.flush();

        assertThat(entrepriseRepository.findById(sauvegardee.getId())).contains(sauvegardee);
        assertThat(entrepriseRepository.findAll()).contains(sauvegardee);
        assertThat(entrepriseRepository.existsByEmail("contact@example.test")).isTrue();
        assertThat(entrepriseRepository.existsByEmailAndIdNot("contact@example.test", sauvegardee.getId())).isFalse();

        entrepriseRepository.delete(sauvegardee);
        assertThat(entrepriseRepository.findById(sauvegardee.getId())).isEmpty();
    }
}
