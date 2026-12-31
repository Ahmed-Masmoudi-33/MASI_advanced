package tn.iit.gestionstages.presentation.rest;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.FabriqueEntites;
import tn.iit.gestionstages.presentation.rest.controllers.EnseignantController;
import tn.iit.gestionstages.presentation.rest.exception.GestionErreursRest;
import tn.iit.gestionstages.service.CompteService;
import tn.iit.gestionstages.service.EnseignantService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EnseignantControllerTest {
    private static final String URL = "/api/enseignants";
    private static final String PAYLOAD = """
            {"nom":"Test","prenom":"Enseignant","email":"enseignant@example.test"}
            """;

    private final EnseignantService service = mock(EnseignantService.class);
    private final CompteService compteService = mock(CompteService.class);
    private MockMvc mvc;
    private Enseignant entite;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void configurer() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new EnseignantController(service, compteService))
                .setControllerAdvice(new GestionErreursRest())
                .setValidator(validator)
                .build();
        entite = FabriqueEntites.enseignant("Test", "Enseignant", "enseignant@example.test");
        ReflectionTestUtils.setField(entite, "id", 1L);
    }

    @AfterEach
    void fermerValidateur() {
        validator.close();
    }

    @Test
    void listerRetourneDesDtoSansRelations() throws Exception {
        when(service.obtenirTous()).thenReturn(List.of(entite));
        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].email").value("enseignant@example.test"))
                .andExpect(jsonPath("$[0].stages").doesNotExist());
    }

    @Test
    void consulter() throws Exception {
        when(service.obtenirParId(1L)).thenReturn(entite);
        mvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void creer() throws Exception {
        when(service.creer(any(Enseignant.class))).thenReturn(entite);
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(PAYLOAD))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/1"))
                .andExpect(jsonPath("$.id").value(1));
        verify(service).creer(argThat(e -> e.getEmail().equals("enseignant@example.test") && e.getId() == null));
    }

    @Test
    void modifier() throws Exception {
        when(service.modifier(eq(1L), any(Enseignant.class))).thenReturn(entite);
        mvc.perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(PAYLOAD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
        verify(service).modifier(eq(1L), any(Enseignant.class));
    }

    @Test
    void supprimer() throws Exception {
        mvc.perform(delete(URL + "/1")).andExpect(status().isNoContent());
        verify(service).supprimer(1L);
    }

    @Test
    void validerRequeteAvantService() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nom").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
        verifyNoInteractions(service);
    }

    @Test
    void gererRessourceIntrouvable() throws Exception {
        when(service.obtenirParId(999L)).thenThrow(new EntityNotFoundException("Ressource introuvable."));
        mvc.perform(get(URL + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void gererConflitDeSuppression() throws Exception {
        doThrow(new DataIntegrityViolationException("foreign key")).when(service).supprimer(1L);
        mvc.perform(delete(URL + "/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
