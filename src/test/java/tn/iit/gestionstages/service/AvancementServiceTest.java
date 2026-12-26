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
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutAvancement;
import tn.iit.gestionstages.repository.AvancementRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class AvancementServiceTest {

    @Mock
    private AvancementRepository avancementRepository;

    @Mock
    private StageRepository stageRepository;

    private AvancementService avancementService;
    private Stage stage;

    @BeforeEach
    void initialiserService() {
        avancementService = new AvancementService(avancementRepository, stageRepository);
        Etudiant etudiant = DonneesServiceTest.avecId(DonneesServiceTest.etudiant("avancement-e@example.test"), 1L);
        Enseignant enseignant = DonneesServiceTest.avecId(
                DonneesServiceTest.enseignant("avancement-p@example.test"), 2L);
        Entreprise entreprise = DonneesServiceTest.avecId(
                DonneesServiceTest.entreprise("avancement-c@example.test"), 3L);
        stage = DonneesServiceTest.avecId(DonneesServiceTest.stage(etudiant, enseignant, entreprise), 4L);
    }

    @Test
    void creeAvancementAvecStatutEnumEtStageExistant() {
        Avancement avancement = DonneesServiceTest.avancement(stage);
        when(stageRepository.findById(stage.getId())).thenReturn(Optional.of(stage));
        when(avancementRepository.save(avancement)).thenReturn(avancement);

        Avancement sauvegarde = avancementService.creer(avancement);
        assertThat(sauvegarde.getStatut()).isEqualTo(StatutAvancement.EN_COURS);
        assertThat(sauvegarde.getStage()).isSameAs(stage);
    }

    @Test
    void refuseStatutManquantOuStageIntrouvable() {
        Avancement sansStatut = DonneesServiceTest.avancement(stage);
        sansStatut.setStatut(null);
        assertThatThrownBy(() -> avancementService.creer(sansStatut))
                .isInstanceOf(IllegalArgumentException.class);

        when(stageRepository.findById(stage.getId())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> avancementService.creer(DonneesServiceTest.avancement(stage)))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void modifieConsulteEtSupprimeUnAvancement() {
        Long id = 8L;
        Avancement enregistre = DonneesServiceTest.avecId(DonneesServiceTest.avancement(stage), id);
        Avancement demande = DonneesServiceTest.avancement(stage);
        demande.setDescription("Description modifiée");
        when(avancementRepository.findById(id)).thenReturn(Optional.of(enregistre));
        when(avancementRepository.findAll()).thenReturn(List.of(enregistre));
        when(stageRepository.findById(stage.getId())).thenReturn(Optional.of(stage));
        when(avancementRepository.save(enregistre)).thenReturn(enregistre);

        assertThat(avancementService.modifier(id, demande).getDescription()).isEqualTo("Description modifiée");
        assertThat(avancementService.obtenirTous()).containsExactly(enregistre);
        assertThat(avancementService.obtenirParId(id)).isSameAs(enregistre);
        avancementService.supprimer(id);
        verify(avancementRepository).delete(enregistre);
    }

    @Test
    void leveErreurPourUnAvancementIntrouvable() {
        when(avancementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> avancementService.obtenirParId(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void refuseModificationEtSuppressionDAvancementIntrouvable() {
        when(avancementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> avancementService.modifier(
                99L, DonneesServiceTest.avancement(stage)))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> avancementService.supprimer(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
