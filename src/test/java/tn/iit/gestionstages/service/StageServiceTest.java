package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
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
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class StageServiceTest {

    @Mock
    private StageRepository stageRepository;

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    private StageService stageService;
    private Etudiant etudiant;
    private Enseignant enseignant;
    private Entreprise entreprise;

    @BeforeEach
    void initialiserServiceEtReferences() {
        stageService = new StageService(
                stageRepository, etudiantRepository, enseignantRepository, entrepriseRepository);
        etudiant = DonneesServiceTest.avecId(DonneesServiceTest.etudiant("stage-etudiant@example.test"), 1L);
        enseignant = DonneesServiceTest.avecId(DonneesServiceTest.enseignant("stage-enseignant@example.test"), 2L);
        entreprise = DonneesServiceTest.avecId(DonneesServiceTest.entreprise("stage-entreprise@example.test"), 3L);
    }

    @Test
    void creeStageAvecReferencesChargeesQuandAucunStageActifExiste() {
        Stage stage = DonneesServiceTest.stage(etudiant, enseignant, entreprise);
        preparerReferencesExistantes();
        when(stageRepository.existsByEtudiant_IdAndStatut(etudiant.getId(), StatutStage.EN_COURS))
                .thenReturn(false);
        when(stageRepository.save(stage)).thenReturn(stage);

        Stage sauvegarde = stageService.creer(stage);

        assertThat(sauvegarde.getEtudiant()).isSameAs(etudiant);
        assertThat(sauvegarde.getEnseignant()).isSameAs(enseignant);
        assertThat(sauvegarde.getEntreprise()).isSameAs(entreprise);
    }

    @Test
    void refuseDeuxiemeStageEnCoursPourUnEtudiant() {
        Stage stage = DonneesServiceTest.stage(etudiant, enseignant, entreprise);
        preparerReferencesExistantes();
        when(stageRepository.existsByEtudiant_IdAndStatut(etudiant.getId(), StatutStage.EN_COURS))
                .thenReturn(true);

        assertThatThrownBy(() -> stageService.creer(stage))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("L'étudiant possède déjà un stage avec le statut EN_COURS.");
    }

    @Test
    void neRecherchePasDeDoublonPourUnStageQuiNestPasEnCours() {
        Stage stage = DonneesServiceTest.stage(etudiant, enseignant, entreprise);
        stage.setStatut(StatutStage.PLANIFIE);
        preparerReferencesExistantes();
        when(stageRepository.save(stage)).thenReturn(stage);

        assertThat(stageService.creer(stage).getStatut()).isEqualTo(StatutStage.PLANIFIE);
    }

    @Test
    void refuseDateFinEgaleOuAvantDateDebut() {
        Stage stage = DonneesServiceTest.stage(etudiant, enseignant, entreprise);
        stage.setDateFin(stage.getDateDebut());

        assertThatThrownBy(() -> stageService.creer(stage))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La date de fin doit être postérieure à la date de début.");

        stage.setDateFin(LocalDate.of(2025, 8, 31));
        assertThatThrownBy(() -> stageService.creer(stage))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La date de fin doit être postérieure à la date de début.");
    }

    @Test
    void refuseStatutManquant() {
        Stage stage = DonneesServiceTest.stage(etudiant, enseignant, entreprise);
        stage.setStatut(null);

        assertThatThrownBy(() -> stageService.creer(stage))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Le statut du stage est obligatoire.");
    }

    @Test
    void refuseEtudiantEnseignantOuEntrepriseIntrouvable() {
        Stage stage = DonneesServiceTest.stage(etudiant, enseignant, entreprise);
        when(etudiantRepository.findById(etudiant.getId())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> stageService.creer(stage)).isInstanceOf(EntityNotFoundException.class);

        when(etudiantRepository.findById(etudiant.getId())).thenReturn(Optional.of(etudiant));
        when(enseignantRepository.findById(enseignant.getId())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> stageService.creer(stage)).isInstanceOf(EntityNotFoundException.class);

        when(enseignantRepository.findById(enseignant.getId())).thenReturn(Optional.of(enseignant));
        when(entrepriseRepository.findById(entreprise.getId())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> stageService.creer(stage)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void modifierStageIgnoreLeStageEnregistreDansLaRechercheDesDoublons() {
        Long id = 12L;
        Stage enregistre = DonneesServiceTest.avecId(
                DonneesServiceTest.stage(etudiant, enseignant, entreprise), id);
        Stage demande = DonneesServiceTest.stage(etudiant, enseignant, entreprise);
        demande.setSujet("Sujet modifie");
        when(stageRepository.findById(id)).thenReturn(Optional.of(enregistre));
        preparerReferencesExistantes();
        when(stageRepository.existsByEtudiant_IdAndStatutAndIdNot(
                etudiant.getId(), StatutStage.EN_COURS, id)).thenReturn(false);
        when(stageRepository.save(enregistre)).thenReturn(enregistre);

        Stage modifie = stageService.modifier(id, demande);

        assertThat(modifie.getSujet()).isEqualTo("Sujet modifie");
        verify(stageRepository).existsByEtudiant_IdAndStatutAndIdNot(
                etudiant.getId(), StatutStage.EN_COURS, id);
    }

    @Test
    void consulteTousEtParIdentifiantEtSupprime() {
        Stage stage = DonneesServiceTest.avecId(
                DonneesServiceTest.stage(etudiant, enseignant, entreprise), 5L);
        when(stageRepository.findAll()).thenReturn(List.of(stage));
        when(stageRepository.findById(5L)).thenReturn(Optional.of(stage));

        assertThat(stageService.obtenirTous()).containsExactly(stage);
        assertThat(stageService.obtenirParId(5L)).isSameAs(stage);
        stageService.supprimer(5L);
        verify(stageRepository).delete(stage);
    }

    @Test
    void leveErreurQuandStageIntrouvable() {
        when(stageRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stageService.obtenirParId(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void refuseModificationEtSuppressionDUnStageIntrouvable() {
        when(stageRepository.findById(99L)).thenReturn(Optional.empty());
        Stage demande = DonneesServiceTest.stage(etudiant, enseignant, entreprise);

        assertThatThrownBy(() -> stageService.modifier(99L, demande))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> stageService.supprimer(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    private void preparerReferencesExistantes() {
        when(etudiantRepository.findById(etudiant.getId())).thenReturn(Optional.of(etudiant));
        when(enseignantRepository.findById(enseignant.getId())).thenReturn(Optional.of(enseignant));
        when(entrepriseRepository.findById(entreprise.getId())).thenReturn(Optional.of(entreprise));
    }
}
