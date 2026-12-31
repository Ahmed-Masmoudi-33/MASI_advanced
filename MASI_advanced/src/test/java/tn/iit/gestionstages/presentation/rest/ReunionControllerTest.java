package tn.iit.gestionstages.presentation.rest;

import java.time.LocalDateTime;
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
import tn.iit.gestionstages.application.service.ReunionApiService;
import tn.iit.gestionstages.entity.*;
import tn.iit.gestionstages.presentation.rest.controllers.ReunionController;
import tn.iit.gestionstages.presentation.rest.exception.GestionErreursRest;
import tn.iit.gestionstages.security.AccesMetier;
import tn.iit.gestionstages.security.TestSecuritySupport;
import tn.iit.gestionstages.repository.*;
import tn.iit.gestionstages.service.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReunionControllerTest {
    private static final String URL = "/api/reunions";
    private static final String PAYLOAD = """
            {"stageId":10,"dateHeure":"2027-03-10T10:30:00","compteRendu":"Point de suivi"}
            """;

    private final ReunionRepository repository = mock(ReunionRepository.class);
    private final StageRepository stages = mock(StageRepository.class);
    private MockMvc mvc;
    private LocalValidatorFactoryBean validator;
    private Reunion entite;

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
        entite = FabriqueSuivi.reunion(stage, LocalDateTime.of(2027, 3, 10, 10, 30), "Point de suivi");
        Reunion autre = FabriqueSuivi.reunion(autreStage, LocalDateTime.of(2027, 3, 10, 10, 30), "Autre");
        ReflectionTestUtils.setField(entite, "id", 20L);
        ReflectionTestUtils.setField(autre, "id", 21L);
        when(repository.findAll()).thenReturn(List.of(entite, autre));
        when(repository.findById(20L)).thenReturn(Optional.of(entite));
        when(repository.trouverPourModification(20L)).thenReturn(Optional.of(entite));
        when(repository.save(any(Reunion.class))).thenAnswer(invocation -> {
            Reunion valeur = invocation.getArgument(0);
            if (valeur.getId() == null) ReflectionTestUtils.setField(valeur, "id", 22L);
            return valeur;
        });

        StageService stageService = new StageService(stages, mock(EtudiantRepository.class),
                mock(EnseignantRepository.class), mock(EntrepriseRepository.class));
        ReunionApiService api = new ReunionApiService(new ReunionService(repository, stages), stageService);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new ReunionController(api, new AccesMetier(stageService)))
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
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].stageId").value(10));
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
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.stageId").value(10))
                .andExpect(jsonPath("$.stage").doesNotExist());
    }

    @Test
    void creer() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(PAYLOAD))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/22"))
                .andExpect(jsonPath("$.stageId").value(10))
                .andExpect(jsonPath("$.reponseEtudiant").value("EN_ATTENTE"));
        verify(repository).save(any(Reunion.class));
    }

    @Test
    void modifier() throws Exception {
        mvc.perform(put(URL + "/20").contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("Point de suivi", "Information modifiée")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compteRendu").value("Information modifiée"));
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
                .andExpect(jsonPath("$.fieldErrors.dateHeure").exists());
        verify(repository, never()).save(any(Reunion.class));
    }

    @Test
    void refuserStageInexistant() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("\"stageId\":10", "\"stageId\":999")))
                .andExpect(status().isNotFound());
        verify(repository, never()).save(any(Reunion.class));
    }

    @Test
    void refuserDateInvalide() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("2027-03-10T10:30:00", "date-invalide")))
                .andExpect(status().isBadRequest());
        verify(repository, never()).save(any(Reunion.class));
    }

    @Test
    void ressourceIntrouvable() throws Exception {
        mvc.perform(get(URL + "/999")).andExpect(status().isNotFound());
    }

    private static final String REPONSE_ACCEPTEE = """
            {"reponse":"ACCEPTEE","dateHeure":"2027-03-10T10:30:00"}
            """;

    @Test
    void etudiantAccepteEtEnseignantVoitLaReponse() throws Exception {
        TestSecuritySupport.asEtudiant(1L);
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON).content(REPONSE_ACCEPTEE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reponseEtudiant").value("ACCEPTEE"))
                .andExpect(jsonPath("$.dateReponseEtudiant").exists());
        verify(repository).save(entite);

        TestSecuritySupport.asEnseignant(3L);
        mvc.perform(get(URL)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].reponseEtudiant").value("ACCEPTEE"));
    }

    @Test
    void etudiantRefuseEtLaReponseEstDefinitive() throws Exception {
        TestSecuritySupport.asEtudiant(1L);
        String refus = REPONSE_ACCEPTEE.replace("ACCEPTEE", "REFUSEE");
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON).content(refus))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reponseEtudiant").value("REFUSEE"));
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON).content(refus))
                .andExpect(status().isOk());
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON).content(REPONSE_ACCEPTEE))
                .andExpect(status().isConflict());
        verify(repository, times(1)).save(entite);
    }

    @Test
    void autreEtudiantNePeutPasRepondre() throws Exception {
        TestSecuritySupport.asEtudiant(2L);
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON).content(REPONSE_ACCEPTEE))
                .andExpect(status().isForbidden());
        verify(repository, never()).save(any(Reunion.class));
    }

    @Test
    void enseignantEtAdminNePeuventPasRepondrePourEtudiant() throws Exception {
        TestSecuritySupport.asEnseignant(3L);
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON).content(REPONSE_ACCEPTEE))
                .andExpect(status().isForbidden());
        TestSecuritySupport.asAdmin();
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON).content(REPONSE_ACCEPTEE))
                .andExpect(status().isForbidden());
        verify(repository, never()).save(any(Reunion.class));
    }

    @Test
    void reponseInvalideOuCreneauObsoleteRefuses() throws Exception {
        TestSecuritySupport.asEtudiant(1L);
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON)
                        .content(REPONSE_ACCEPTEE.replace("ACCEPTEE", "EN_ATTENTE")))
                .andExpect(status().isBadRequest());
        mvc.perform(patch(URL + "/20/reponse").contentType(MediaType.APPLICATION_JSON)
                        .content(REPONSE_ACCEPTEE.replace("10:30:00", "11:30:00")))
                .andExpect(status().isConflict());
        verify(repository, never()).save(any(Reunion.class));
    }

    @Test
    void enseignantNePeutPasDeplacerUneReunionQuiNeLuiAppartientPas() throws Exception {
        TestSecuritySupport.asEnseignant(4L);
        mvc.perform(put(URL + "/20").contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("\"stageId\":10", "\"stageId\":11")))
                .andExpect(status().isForbidden());
        verify(repository, never()).save(any(Reunion.class));
    }

    @Test
    void replanificationReinitialiseReponse() throws Exception {
        entite.enregistrerReponse(ReponseReunion.ACCEPTEE, LocalDateTime.now());
        mvc.perform(put(URL + "/20").contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("10:30:00", "11:30:00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reponseEtudiant").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.dateReponseEtudiant").doesNotExist());
    }

    @Test
    void compteRenduFacultatif() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD.replace("\"compteRendu\":\"Point de suivi\"", "\"compteRendu\":null")))
                .andExpect(status().isCreated());
        verify(repository).save(argThat(item -> item.getCompteRendu() == null));
    }

}
