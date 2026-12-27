package tn.iit.gestionstages.presentation.rest;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.iit.gestionstages.application.service.StatistiqueApiService;
import tn.iit.gestionstages.entity.*;
import tn.iit.gestionstages.presentation.rest.controllers.StatistiqueController;
import tn.iit.gestionstages.presentation.rest.exception.GestionErreursRest;
import tn.iit.gestionstages.service.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StatistiqueControllerTest {
    private final EtudiantService etudiants = mock(EtudiantService.class);
    private final EnseignantService enseignants = mock(EnseignantService.class);
    private final EntrepriseService entreprises = mock(EntrepriseService.class);
    private final StageService stages = mock(StageService.class);
    private final ReunionService reunions = mock(ReunionService.class);
    private final ObservationService observations = mock(ObservationService.class);
    private final AvancementService avancements = mock(AvancementService.class);
    private final LivrableService livrables = mock(LivrableService.class);
    private MockMvc mvc;

    @BeforeEach
    void configurer() {
        when(etudiants.obtenirTous()).thenReturn(List.of());
        when(enseignants.obtenirTous()).thenReturn(List.of());
        when(entreprises.obtenirToutes()).thenReturn(List.of());
        when(stages.obtenirTous()).thenReturn(List.of());
        when(reunions.obtenirToutes()).thenReturn(List.of());
        when(observations.obtenirToutes()).thenReturn(List.of());
        when(avancements.obtenirTous()).thenReturn(List.of());
        when(livrables.obtenirTous()).thenReturn(List.of());
        StatistiqueApiService service = new StatistiqueApiService(etudiants, enseignants,
                entreprises, stages, reunions, observations, avancements, livrables);
        mvc = MockMvcBuilders.standaloneSetup(new StatistiqueController(service))
                .setControllerAdvice(new GestionErreursRest()).build();
    }

    @Test
    void baseVide() throws Exception {
        mvc.perform(get("/api/statistiques")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEtudiants").value(0))
                .andExpect(jsonPath("$.totalEnseignants").value(0))
                .andExpect(jsonPath("$.totalEntreprises").value(0))
                .andExpect(jsonPath("$.totalStages").value(0))
                .andExpect(jsonPath("$.totalReunions").value(0))
                .andExpect(jsonPath("$.totalObservations").value(0))
                .andExpect(jsonPath("$.totalAvancements").value(0))
                .andExpect(jsonPath("$.totalLivrables").value(0))
                .andExpect(jsonPath("$.stagesParStatut.PLANIFIE").value(0))
                .andExpect(jsonPath("$.stagesParStatut.EN_COURS").value(0))
                .andExpect(jsonPath("$.stagesParStatut.TERMINE").value(0))
                .andExpect(jsonPath("$.stagesParStatut.ANNULE").value(0))
                .andExpect(jsonPath("$.avancementsParStatut.EN_ATTENTE").value(0))
                .andExpect(jsonPath("$.avancementsParStatut.EN_COURS").value(0))
                .andExpect(jsonPath("$.avancementsParStatut.TERMINE").value(0))
                .andExpect(jsonPath("$.stagesParAnneeUniversitaire").isEmpty())
                .andExpect(jsonPath("$.tauxStagesTermines").value(0.0));
    }

    @Test
    void donneesReellesDuServiceEtTauxArrondi() throws Exception {
        Etudiant e = FabriqueEntites.etudiant("Test", "Ahmed", "a@example.test");
        Enseignant t = FabriqueEntites.enseignant("Test", "Sarra", "s@example.test");
        Entreprise c = FabriqueEntites.entreprise("Tech", "Sfax", "74234567", "c@example.test");
        Stage termine = FabriqueStages.creer("A", "Stage A", "2025-2026",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 1), StatutStage.TERMINE, e, t, c);
        Stage enCours = FabriqueStages.creer("B", "Stage B", "2026-2027",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 1), StatutStage.EN_COURS, e, t, c);
        Stage annule = FabriqueStages.creer("C", "Stage C", "2026-2027",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 1), StatutStage.ANNULE, e, t, c);
        when(etudiants.obtenirTous()).thenReturn(List.of(e));
        when(enseignants.obtenirTous()).thenReturn(List.of(t));
        when(entreprises.obtenirToutes()).thenReturn(List.of(c));
        when(stages.obtenirTous()).thenReturn(List.of(termine, enCours, annule));
        when(reunions.obtenirToutes()).thenReturn(List.of(
                FabriqueSuivi.reunion(enCours, LocalDate.of(2027, 3, 1).atTime(10, 0), "Suivi")));
        when(observations.obtenirToutes()).thenReturn(List.of(
                FabriqueSuivi.observation(enCours, LocalDate.of(2027, 3, 1), "Observation")));
        when(avancements.obtenirTous()).thenReturn(List.of(
                FabriqueAvancementsLivrables.avancement(enCours, "A", LocalDate.of(2027, 3, 1), StatutAvancement.EN_ATTENTE),
                FabriqueAvancementsLivrables.avancement(enCours, "B", LocalDate.of(2027, 3, 2), StatutAvancement.TERMINE)));
        when(livrables.obtenirTous()).thenReturn(List.of(
                FabriqueAvancementsLivrables.livrable(enCours, "Rapport", null,
                        "https://example.com/rapport.pdf", LocalDate.of(2027, 3, 1))));

        mvc.perform(get("/api/statistiques")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEtudiants").value(1))
                .andExpect(jsonPath("$.totalEnseignants").value(1))
                .andExpect(jsonPath("$.totalEntreprises").value(1))
                .andExpect(jsonPath("$.totalStages").value(3))
                .andExpect(jsonPath("$.totalReunions").value(1))
                .andExpect(jsonPath("$.totalObservations").value(1))
                .andExpect(jsonPath("$.totalAvancements").value(2))
                .andExpect(jsonPath("$.totalLivrables").value(1))
                .andExpect(jsonPath("$.stagesParStatut.PLANIFIE").value(0))
                .andExpect(jsonPath("$.stagesParStatut.EN_COURS").value(1))
                .andExpect(jsonPath("$.stagesParStatut.TERMINE").value(1))
                .andExpect(jsonPath("$.stagesParStatut.ANNULE").value(1))
                .andExpect(jsonPath("$.stagesParAnneeUniversitaire['2025-2026']").value(1))
                .andExpect(jsonPath("$.stagesParAnneeUniversitaire['2026-2027']").value(2))
                .andExpect(jsonPath("$.avancementsParStatut.EN_ATTENTE").value(1))
                .andExpect(jsonPath("$.avancementsParStatut.EN_COURS").value(0))
                .andExpect(jsonPath("$.avancementsParStatut.TERMINE").value(1))
                .andExpect(jsonPath("$.tauxStagesTermines").value(33.33));

        verify(stages).obtenirTous();
        verify(avancements).obtenirTous();
    }

    @Test
    void tauxCentPourCent() throws Exception {
        Stage stage = mock(Stage.class);
        when(stage.getStatut()).thenReturn(StatutStage.TERMINE);
        when(stage.getAnneeUniversitaire()).thenReturn("2026-2027");
        when(stages.obtenirTous()).thenReturn(List.of(stage));
        mvc.perform(get("/api/statistiques")).andExpect(status().isOk())
                .andExpect(jsonPath("$.tauxStagesTermines").value(100.0))
                .andExpect(jsonPath("$.stagesParStatut.TERMINE").value(1));
    }
}
