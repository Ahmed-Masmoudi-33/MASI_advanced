package tn.iit.gestionstages.presentation.rest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import tn.iit.gestionstages.application.service.StageApiService;
import tn.iit.gestionstages.entity.*;
import tn.iit.gestionstages.presentation.rest.controllers.StageController;
import tn.iit.gestionstages.presentation.rest.exception.GestionErreursRest;
import tn.iit.gestionstages.security.AccesMetier;
import tn.iit.gestionstages.security.TestSecuritySupport;
import tn.iit.gestionstages.repository.*;
import tn.iit.gestionstages.service.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Contrôleur, DTO et vrais services métier ; repositories simulés, aucune base requise. */
class StageControllerTest {
    private static final String URL = "/api/stages";
    private static final String PAYLOAD = """
            {
              "sujet":"Application web",
              "description":"Gestion des stages",
              "anneeUniversitaire":"2026-2027",
              "dateDebut":"2027-02-01",
              "dateFin":"2027-06-30",
              "statut":"EN_COURS",
              "etudiantId":1,
              "enseignantId":2,
              "entrepriseId":4
            }
            """;

    private final StageRepository stageRepository = mock(StageRepository.class);
    private final EtudiantRepository etudiantRepository = mock(EtudiantRepository.class);
    private final EnseignantRepository enseignantRepository = mock(EnseignantRepository.class);
    private final EntrepriseRepository entrepriseRepository = mock(EntrepriseRepository.class);
    private Stage stage;
    private Stage autreStage;
    private MockMvc mvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void configurer() {
        TestSecuritySupport.asAdmin();
        Etudiant etudiant = FabriqueEntites.etudiant("Ben Ali", "Ahmed", "ahmed@example.test");
        Etudiant autreEtudiant = FabriqueEntites.etudiant("Ben Salem", "Amine", "amine@example.test");
        Enseignant enseignant = FabriqueEntites.enseignant("Trabelsi", "Mohamed", "m@example.test");
        Enseignant autreEnseignant = FabriqueEntites.enseignant("Mansour", "Sarra", "s@example.test");
        Entreprise entreprise = FabriqueEntites.entreprise("Tech", "Sfax", "74234567", "tech@example.test");
        ReflectionTestUtils.setField(etudiant, "id", 1L);
        ReflectionTestUtils.setField(autreEtudiant, "id", 5L);
        ReflectionTestUtils.setField(enseignant, "id", 2L);
        ReflectionTestUtils.setField(autreEnseignant, "id", 3L);
        ReflectionTestUtils.setField(entreprise, "id", 4L);
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(etudiantRepository.findById(5L)).thenReturn(Optional.of(autreEtudiant));
        when(enseignantRepository.findById(2L)).thenReturn(Optional.of(enseignant));
        when(enseignantRepository.findById(3L)).thenReturn(Optional.of(autreEnseignant));
        when(entrepriseRepository.findById(4L)).thenReturn(Optional.of(entreprise));

        stage = FabriqueStages.creer("Application web", "Gestion des stages", "2026-2027",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30), StatutStage.EN_COURS,
                etudiant, enseignant, entreprise);
        autreStage = FabriqueStages.creer("Analyse", "Autre projet", "2026-2027",
                LocalDate.of(2027, 3, 1), LocalDate.of(2027, 7, 30), StatutStage.PLANIFIE,
                autreEtudiant, autreEnseignant, entreprise);
        ReflectionTestUtils.setField(stage, "id", 10L);
        ReflectionTestUtils.setField(autreStage, "id", 11L);
        when(stageRepository.findAll()).thenReturn(List.of(stage, autreStage));
        when(stageRepository.findById(10L)).thenReturn(Optional.of(stage));
        when(stageRepository.save(any(Stage.class))).thenAnswer(invocation -> {
            Stage valeur = invocation.getArgument(0);
            if (valeur.getId() == null) {
                ReflectionTestUtils.setField(valeur, "id", 12L);
            }
            return valeur;
        });

        StageService metier = new StageService(stageRepository, etudiantRepository,
                enseignantRepository, entrepriseRepository);
        StageApiService api = new StageApiService(metier, new EtudiantService(etudiantRepository),
                new EnseignantService(enseignantRepository), new EntrepriseService(entrepriseRepository));
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new StageController(api, mock(AccesMetier.class)))
                .setControllerAdvice(new GestionErreursRest()).setValidator(validator).build();
    }

    @AfterEach
    void fermer() {
        TestSecuritySupport.clear();
        validator.close();
    }

    @Test
    void lister() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void filtrerParEtudiant() throws Exception {
        mvc.perform(get(URL).param("etudiantId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10));
    }

    @Test
    void filtrerParEnseignantEtStatutEtEntreprise() throws Exception {
        mvc.perform(get(URL).param("enseignantId", "3").param("statut", "PLANIFIE")
                        .param("entrepriseId", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(11));
        mvc.perform(get(URL).param("enseignantId", "3").param("statut", "EN_COURS"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void consulterSansGrapheJpa() throws Exception {
        mvc.perform(get(URL + "/10")).andExpect(status().isOk())
                .andExpect(jsonPath("$.etudiant.id").value(1))
                .andExpect(jsonPath("$.enseignant.id").value(2))
                .andExpect(jsonPath("$.entreprise.id").value(4))
                .andExpect(jsonPath("$.etudiant.stages").doesNotExist())
                .andExpect(jsonPath("$.reunions").doesNotExist());
    }

    @Test
    void creer() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(PAYLOAD))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/12"))
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.statut").value("EN_COURS"));
        verify(stageRepository).save(any(Stage.class));
    }

    @Test
    void modifier() throws Exception {
        mvc.perform(put(URL + "/10").contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("Application web", "Application modifiée")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("Application modifiée"));
        verify(stageRepository).save(stage);
    }

    @Test
    void affecterEnseignantSansModifierLesAutresChamps() throws Exception {
        mvc.perform(patch(URL + "/10/enseignant").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enseignantId\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enseignant.id").value(3))
                .andExpect(jsonPath("$.sujet").value("Application web"))
                .andExpect(jsonPath("$.statut").value("EN_COURS"))
                .andExpect(jsonPath("$.etudiant.id").value(1))
                .andExpect(jsonPath("$.entreprise.id").value(4));
        verify(stageRepository).save(stage);
    }

    @Test
    void supprimer() throws Exception {
        mvc.perform(delete(URL + "/10")).andExpect(status().isNoContent());
        verify(stageRepository).delete(stage);
    }

    @Test
    void validerRequete() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.etudiantId").exists());
        verify(stageRepository, never()).save(any(Stage.class));
    }

    @Test
    void refuserDatesInversees() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("2027-06-30", "2027-01-01")))
                .andExpect(status().isBadRequest());
        verify(stageRepository, never()).save(any(Stage.class));
    }

    @Test
    void refuserRelationInexistante() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("\"entrepriseId\":4", "\"entrepriseId\":999")))
                .andExpect(status().isNotFound());
        verify(stageRepository, never()).save(any(Stage.class));
    }

    @Test
    void refuserDeuxStagesEnCoursPourLeMemeEtudiant() throws Exception {
        when(stageRepository.existsByEtudiant_IdAndStatut(1L, StatutStage.EN_COURS)).thenReturn(true);
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(PAYLOAD))
                .andExpect(status().isConflict());
        verify(stageRepository, never()).save(any(Stage.class));
    }

    @Test
    void stageIntrouvable() throws Exception {
        mvc.perform(get(URL + "/999")).andExpect(status().isNotFound());
    }

    @Test
    void enseignantIntrouvableLorsAffectation() throws Exception {
        mvc.perform(patch(URL + "/10/enseignant").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enseignantId\":999}"))
                .andExpect(status().isNotFound());
        verify(stageRepository, never()).save(any(Stage.class));
    }

    @Test
    void statutInvalide() throws Exception {
        mvc.perform(get(URL).param("statut", "INCONNU")).andExpect(status().isBadRequest());
    }

    @Test
    void refuserSuppressionAvecRelations() throws Exception {
        doThrow(new DataIntegrityViolationException("foreign key")).when(stageRepository).delete(stage);
        mvc.perform(delete(URL + "/10")).andExpect(status().isConflict());
    }
}
