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
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class ObservationServiceTest {

    @Mock
    private ObservationRepository observationRepository;

    @Mock
    private StageRepository stageRepository;

    private ObservationService observationService;
    private Stage stage;

    @BeforeEach
    void initialiserService() {
        observationService = new ObservationService(observationRepository, stageRepository);
        Etudiant etudiant = DonneesServiceTest.avecId(DonneesServiceTest.etudiant("observation-e@example.test"), 1L);
        Enseignant enseignant = DonneesServiceTest.avecId(
                DonneesServiceTest.enseignant("observation-p@example.test"), 2L);
        Entreprise entreprise = DonneesServiceTest.avecId(
                DonneesServiceTest.entreprise("observation-c@example.test"), 3L);
        stage = DonneesServiceTest.avecId(DonneesServiceTest.stage(etudiant, enseignant, entreprise), 4L);
    }

    @Test
    void creeObservationLieeAuStageExistant() {
        Observation observation = DonneesServiceTest.observation(stage);
        when(stageRepository.findById(stage.getId())).thenReturn(Optional.of(stage));
        when(observationRepository.save(observation)).thenReturn(observation);

        assertThat(observationService.creer(observation).getStage()).isSameAs(stage);
    }

    @Test
    void refuseObservationNulleOuAssocieeAUnStageIntrouvable() {
        assertThatThrownBy(() -> observationService.creer(null))
                .isInstanceOf(IllegalArgumentException.class);

        when(stageRepository.findById(stage.getId())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> observationService.creer(DonneesServiceTest.observation(stage)))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void modifieConsulteEtSupprimeUneObservation() {
        Long id = 8L;
        Observation enregistree = DonneesServiceTest.avecId(DonneesServiceTest.observation(stage), id);
        Observation demande = DonneesServiceTest.observation(stage);
        demande.setContenu("Observation modifiée");
        when(observationRepository.findById(id)).thenReturn(Optional.of(enregistree));
        when(observationRepository.findAll()).thenReturn(List.of(enregistree));
        when(stageRepository.findById(stage.getId())).thenReturn(Optional.of(stage));
        when(observationRepository.save(enregistree)).thenReturn(enregistree);

        assertThat(observationService.modifier(id, demande).getContenu()).isEqualTo("Observation modifiée");
        assertThat(observationService.obtenirToutes()).containsExactly(enregistree);
        assertThat(observationService.obtenirParId(id)).isSameAs(enregistree);
        observationService.supprimer(id);
        verify(observationRepository).delete(enregistree);
    }

    @Test
    void leveErreurPourUneObservationIntrouvable() {
        when(observationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> observationService.obtenirParId(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void refuseModificationEtSuppressionDObservationIntrouvable() {
        when(observationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> observationService.modifier(
                99L, DonneesServiceTest.observation(stage)))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> observationService.supprimer(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
