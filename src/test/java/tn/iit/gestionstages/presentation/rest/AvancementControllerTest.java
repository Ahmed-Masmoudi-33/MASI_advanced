package tn.iit.gestionstages.presentation.rest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import tn.iit.gestionstages.application.service.AvancementApiService;
import tn.iit.gestionstages.entity.*;
import tn.iit.gestionstages.presentation.rest.controllers.AvancementController;
import tn.iit.gestionstages.presentation.rest.exception.GestionErreursRest;
import tn.iit.gestionstages.security.AccesMetier;
import tn.iit.gestionstages.security.TestSecuritySupport;
import tn.iit.gestionstages.repository.*;
import tn.iit.gestionstages.service.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AvancementControllerTest {
    private static final String URL = "/api/avancements";
    private static final String PAYLOAD = """
            {"stageId":10,"description":"Creation du backend","dateDeclaration":"2027-03-10","statut":"EN_ATTENTE"}
            """;
    private final AvancementRepository repository = mock(AvancementRepository.class);
    private final StageRepository stages = mock(StageRepository.class);
    private MockMvc mvc;
    private LocalValidatorFactoryBean validator;
    private Avancement entite;

    @BeforeEach
    void configurer() {
        TestSecuritySupport.asAdmin();
        Etudiant e1 = FabriqueEntites.etudiant("Test", "Ahmed", "a@example.test");
        Etudiant e2 = FabriqueEntites.etudiant("Test", "Amine", "b@example.test");
        Enseignant t1 = FabriqueEntites.enseignant("Test", "Mohamed", "m@example.test");
        Enseignant t2 = FabriqueEntites.enseignant("Test", "Sarra", "s@example.test");
        Entreprise entreprise = FabriqueEntites.entreprise("Tech", "Sfax", "74234567", "tech@example.test");
        ReflectionTestUtils.setField(e1, "id", 1L);
        ReflectionTestUtils.setField(e2, "id", 2L);
        ReflectionTestUtils.setField(t1, "id", 3L);
        ReflectionTestUtils.setField(t2, "id", 4L);
        ReflectionTestUtils.setField(entreprise, "id", 5L);

        Stage stage = FabriqueStages.creer("Projet A", "Description", "2026-2027",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30), StatutStage.EN_COURS,
                e1, t1, entreprise);
        Stage autreStage = FabriqueStages.creer("Projet B", "Description", "2026-2027",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30), StatutStage.EN_COURS,
                e2, t2, entreprise);
        ReflectionTestUtils.setField(stage, "id", 10L);
        ReflectionTestUtils.setField(autreStage, "id", 11L);
        when(stages.findById(10L)).thenReturn(Optional.of(stage));
        when(stages.findById(11L)).thenReturn(Optional.of(autreStage));

        entite = FabriqueAvancementsLivrables.avancement(stage, "Creation du backend", LocalDate.of(2027, 3, 10), StatutAvancement.EN_ATTENTE);
        Avancement autre = FabriqueAvancementsLivrables.avancement(autreStage, "Autre", LocalDate.of(2027, 3, 10), StatutAvancement.EN_COURS);
        ReflectionTestUtils.setField(entite, "id", 20L);
        ReflectionTestUtils.setField(autre, "id", 21L);
        when(repository.findAll()).thenReturn(List.of(entite, autre));
        when(repository.findById(20L)).thenReturn(Optional.of(entite));
        when(repository.save(any(Avancement.class))).thenAnswer(invocation -> {
            Avancement valeur = invocation.getArgument(0);
            if (valeur.getId() == null) ReflectionTestUtils.setField(valeur, "id", 22L);
            return valeur;
        });

        StageService stageService = new StageService(stages, mock(EtudiantRepository.class),
                mock(EnseignantRepository.class), mock(EntrepriseRepository.class));
        AvancementApiService api = new AvancementApiService(new AvancementService(repository, stages), stageService);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new AvancementController(api, mock(AccesMetier.class)))
                .setControllerAdvice(new GestionErreursRest()).setValidator(validator).build();
    }

    @AfterEach
    void fermer() {
        TestSecuritySupport.clear();
        validator.close();
    }

    @Test
    void lister() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void filtrerStage() throws Exception {
        mvc.perform(get(URL).param("stageId", "10")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].stageId").value(10));
    }

    @Test
    void filtrerEtudiantEtEnseignant() throws Exception {
        mvc.perform(get(URL).param("etudiantId", "2").param("enseignantId", "4"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(21));
        mvc.perform(get(URL).param("etudiantId", "2").param("enseignantId", "3"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void consulterDtoSansGrapheJpa() throws Exception {
        mvc.perform(get(URL + "/20")).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(20)).andExpect(jsonPath("$.stageId").value(10))
                .andExpect(jsonPath("$.stage").doesNotExist());
    }

    @Test
    void creer() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(PAYLOAD))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/22"))
                .andExpect(jsonPath("$.stageId").value(10));
        verify(repository).save(any(Avancement.class));
    }

    @Test
    void modifier() throws Exception {
        mvc.perform(put(URL + "/20").contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("Creation du backend", "Information modifiee")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Information modifiee"));
        verify(repository).save(entite);
    }

    @Test
    void supprimer() throws Exception {
        mvc.perform(delete(URL + "/20")).andExpect(status().isNoContent());
        verify(repository).delete(entite);
    }

    @Test
    void validerRequete() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.stageId").exists())
                .andExpect(jsonPath("$.fieldErrors.dateDeclaration").exists());
        verify(repository, never()).save(any(Avancement.class));
    }

    @Test
    void refuserStageInexistant() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("\"stageId\":10", "\"stageId\":999")))
                .andExpect(status().isNotFound());
        verify(repository, never()).save(any(Avancement.class));
    }

    @Test
    void refuserDateInvalide() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("2027-03-10", "date-invalide")))
                .andExpect(status().isBadRequest());
        verify(repository, never()).save(any(Avancement.class));
    }

    @Test
    void ressourceIntrouvable() throws Exception {
        mvc.perform(get(URL + "/999")).andExpect(status().isNotFound());
    }

    @Test
    void filtrerParStatut() throws Exception {
        mvc.perform(get(URL).param("statut", "EN_ATTENTE")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(20));
    }

    @Test
    void validerAvancement() throws Exception {
        mvc.perform(patch(URL + "/20/validation")).andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("TERMINE"))
                .andExpect(jsonPath("$.description").value("Creation du backend"))
                .andExpect(jsonPath("$.stageId").value(10));
        verify(repository).save(entite);
    }

    @Test
    void validationIdempotente() throws Exception {
        entite.setStatut(StatutAvancement.TERMINE);
        mvc.perform(patch(URL + "/20/validation")).andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("TERMINE"));
        verify(repository, never()).save(any(Avancement.class));
    }

    @Test
    void refuserValidationParPost() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("EN_ATTENTE", "TERMINE")))
                .andExpect(status().isBadRequest());
        verify(repository, never()).save(any(Avancement.class));
    }

    @Test
    void refuserValidationParPut() throws Exception {
        mvc.perform(put(URL + "/20").contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("EN_ATTENTE", "TERMINE")))
                .andExpect(status().isBadRequest());
        verify(repository, never()).save(any(Avancement.class));
    }

    @Test
    void protegerAvancementValideContreModificationEtSuppression() throws Exception {
        entite.setStatut(StatutAvancement.TERMINE);
        mvc.perform(put(URL + "/20").contentType(MediaType.APPLICATION_JSON).content(PAYLOAD))
                .andExpect(status().isConflict());
        mvc.perform(delete(URL + "/20")).andExpect(status().isConflict());
        verify(repository, never()).save(any(Avancement.class));
        verify(repository, never()).delete(any(Avancement.class));
    }

    @Test
    void validerRessourceIntrouvable() throws Exception {
        mvc.perform(patch(URL + "/999/validation")).andExpect(status().isNotFound());
    }
}
