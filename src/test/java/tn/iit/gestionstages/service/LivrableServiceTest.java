package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class LivrableServiceTest {

    @Mock
    private LivrableRepository livrableRepository;

    @Mock
    private StageRepository stageRepository;

    private LivrableService livrableService;
    private Stage stage;

    @BeforeEach
    void initialiserService() {
        livrableService = new LivrableService(livrableRepository, stageRepository);
        Etudiant etudiant = DonneesServiceTest.avecId(DonneesServiceTest.etudiant("livrable-e@example.test"), 1L);
        Enseignant enseignant = DonneesServiceTest.avecId(
                DonneesServiceTest.enseignant("livrable-p@example.test"), 2L);
        Entreprise entreprise = DonneesServiceTest.avecId(
                DonneesServiceTest.entreprise("livrable-c@example.test"), 3L);
        stage = DonneesServiceTest.avecId(DonneesServiceTest.stage(etudiant, enseignant, entreprise), 4L);
    }

    @Test
    void creeLivrableAvecDescriptionFacultativeEtStageExistant() {
        Livrable livrable = DonneesServiceTest.livrable(stage);
        livrable.setDescription(null);
        when(stageRepository.findById(stage.getId())).thenReturn(Optional.of(stage));
        when(livrableRepository.save(livrable)).thenReturn(livrable);

        Livrable sauvegarde = livrableService.creer(livrable);
        assertThat(sauvegarde.getDescription()).isNull();
        assertThat(sauvegarde.getStage()).isSameAs(stage);
    }

    @Test
    void refuseLivrableNulOuStageIntrouvable() {
        assertThatThrownBy(() -> livrableService.creer(null))
                .isInstanceOf(IllegalArgumentException.class);

        when(stageRepository.findById(stage.getId())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> livrableService.creer(DonneesServiceTest.livrable(stage)))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void modifieConsulteEtSupprimeUnLivrable() {
        Long id = 8L;
        Livrable enregistre = DonneesServiceTest.avecId(DonneesServiceTest.livrable(stage), id);
        Livrable demande = DonneesServiceTest.livrable(stage);
        demande.setTitre("Titre modifié");
        when(livrableRepository.findById(id)).thenReturn(Optional.of(enregistre));
        when(livrableRepository.findAll()).thenReturn(List.of(enregistre));
        when(stageRepository.findById(stage.getId())).thenReturn(Optional.of(stage));
        when(livrableRepository.save(enregistre)).thenReturn(enregistre);

        assertThat(livrableService.modifier(id, demande).getTitre()).isEqualTo("Titre modifié");
        assertThat(livrableService.obtenirTous()).containsExactly(enregistre);
        assertThat(livrableService.obtenirParId(id)).isSameAs(enregistre);
        livrableService.supprimer(id);
        verify(livrableRepository).delete(enregistre);
    }

    @Test
    void leveErreurPourUnLivrableIntrouvable() {
        when(livrableRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> livrableService.obtenirParId(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void refuseModificationEtSuppressionDUnLivrableIntrouvable() {
        when(livrableRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> livrableService.modifier(
                99L, DonneesServiceTest.livrable(stage)))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> livrableService.supprimer(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
