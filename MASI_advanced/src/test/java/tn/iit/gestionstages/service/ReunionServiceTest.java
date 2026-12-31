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
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class ReunionServiceTest {

    @Mock
    private ReunionRepository reunionRepository;

    @Mock
    private StageRepository stageRepository;

    private ReunionService reunionService;
    private Stage stage;

    @BeforeEach
    void initialiserService() {
        reunionService = new ReunionService(reunionRepository, stageRepository);
        Etudiant etudiant = DonneesServiceTest.avecId(DonneesServiceTest.etudiant("reunion-e@example.test"), 1L);
        Enseignant enseignant = DonneesServiceTest.avecId(
                DonneesServiceTest.enseignant("reunion-p@example.test"), 2L);
        Entreprise entreprise = DonneesServiceTest.avecId(
                DonneesServiceTest.entreprise("reunion-c@example.test"), 3L);
        stage = DonneesServiceTest.avecId(DonneesServiceTest.stage(etudiant, enseignant, entreprise), 4L);
    }

    @Test
    void creeReunionAvecStageExistant() {
        Reunion reunion = DonneesServiceTest.reunion(stage);
        when(stageRepository.findById(stage.getId())).thenReturn(Optional.of(stage));
        when(reunionRepository.save(reunion)).thenReturn(reunion);

        assertThat(reunionService.creer(reunion).getStage()).isSameAs(stage);
    }

    @Test
    void refuseReunionSansDateOuAvecStageIntrouvable() {
        Reunion sansDate = DonneesServiceTest.reunion(stage);
        sansDate.setDateHeure(null);
        assertThatThrownBy(() -> reunionService.creer(sansDate))
                .isInstanceOf(IllegalArgumentException.class);

        when(stageRepository.findById(stage.getId())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> reunionService.creer(DonneesServiceTest.reunion(stage)))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void modifieConsulteEtSupprimeUneReunion() {
        Long id = 8L;
        Reunion enregistree = DonneesServiceTest.avecId(DonneesServiceTest.reunion(stage), id);
        Reunion demande = DonneesServiceTest.reunion(stage);
        demande.setCompteRendu("Compte rendu mis à jour");
        when(reunionRepository.findById(id)).thenReturn(Optional.of(enregistree));
        when(reunionRepository.trouverPourModification(id)).thenReturn(Optional.of(enregistree));
        when(reunionRepository.findAll()).thenReturn(List.of(enregistree));
        when(stageRepository.findById(stage.getId())).thenReturn(Optional.of(stage));
        when(reunionRepository.save(enregistree)).thenReturn(enregistree);

        assertThat(reunionService.modifier(id, demande).getCompteRendu())
                .isEqualTo("Compte rendu mis à jour");
        assertThat(reunionService.obtenirToutes()).containsExactly(enregistree);
        assertThat(reunionService.obtenirParId(id)).isSameAs(enregistree);

        reunionService.supprimer(id);
        verify(reunionRepository).delete(enregistree);
    }

    @Test
    void leveErreurPourUneReunionIntrouvable() {
        when(reunionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reunionService.obtenirParId(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void refuseModificationEtSuppressionDUneReunionIntrouvable() {
        when(reunionRepository.findById(99L)).thenReturn(Optional.empty());
        when(reunionRepository.trouverPourModification(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> reunionService.modifier(99L, DonneesServiceTest.reunion(stage)))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> reunionService.supprimer(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
