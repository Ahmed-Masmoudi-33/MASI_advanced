package tn.iit.gestionstages.integration;

import java.util.Objects;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.entity.ReponseReunion;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.security.CompteDetails;
import tn.iit.gestionstages.security.CompteUserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Chaîne réelle : filtres Spring Security, contrôleur, services, JPA et H2. */
@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:reunion_workflow_integration;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ReunionWorkflowIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired CompteUserDetailsService comptes;
    @Autowired StageRepository stages;
    @Autowired ReunionRepository reunions;

    private static final String DATE = "2027-03-10T10:30:00";

    @Test
    void invitationAccepteeOuRefuseeVisibleParEnseignantEtPersistante() throws Exception {
        CompteDetails enseignant = compte("m.zayani@demo.local");
        CompteDetails etudiant = compte("amine.benali@demo.local");
        CompteDetails autreEtudiant = compte("sara.trabelsi@demo.local");
        Cookie enseignantCsrf = csrfCookie(enseignant, "/enseignant/reunions");
        Cookie etudiantCsrf = csrfCookie(etudiant, "/etudiant");
        Cookie autreCsrf = csrfCookie(autreEtudiant, "/etudiant");
        Long stageId = stages.findAll().stream()
                .filter(s -> Objects.equals(s.getEtudiant().getId(), etudiant.getEtudiantId()))
                .findFirst().orElseThrow().getId();

        // La page réellement servie monte React ; le bundle contient la nouvelle section.
        mvc.perform(get("/etudiant").with(user(etudiant)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-react-page=\"etudiant\"")));
        mvc.perform(get("/js/react-app.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("reunions-etudiant-body")));

        for (ReponseReunion decision : new ReponseReunion[]{ReponseReunion.ACCEPTEE, ReponseReunion.REFUSEE}) {
            String invitation = """
                    {"stageId":%d,"dateHeure":"%s","compteRendu":"Invitation intégration"}
                    """.formatted(stageId, DATE);
            String location = mvc.perform(post("/api/reunions")
                            .with(user(enseignant)).cookie(enseignantCsrf).header("X-XSRF-TOKEN", enseignantCsrf.getValue())
                            .contentType(MediaType.APPLICATION_JSON).content(invitation))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.reponseEtudiant").value("EN_ATTENTE"))
                    .andReturn().getResponse().getHeader("Location");
            assertThat(location).isNotNull();
            Long id = Long.valueOf(location.substring(location.lastIndexOf('/') + 1));

            mvc.perform(get("/api/reunions").with(user(etudiant)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.id == " + id + ")].reponseEtudiant").value("EN_ATTENTE"));
            mvc.perform(get("/api/reunions").with(user(autreEtudiant)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());

            String payload = """
                    {"reponse":"%s","dateHeure":"%s"}
                    """.formatted(decision.name(), DATE);
            String endpoint = location + "/reponse";
            mvc.perform(patch(endpoint).with(user(autreEtudiant)).cookie(autreCsrf).header("X-XSRF-TOKEN", autreCsrf.getValue())
                            .contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isForbidden());
            mvc.perform(patch(endpoint).with(user(enseignant)).cookie(enseignantCsrf).header("X-XSRF-TOKEN", enseignantCsrf.getValue())
                            .contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isForbidden());
            mvc.perform(patch(endpoint).with(user(etudiant))
                            .contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isForbidden());
            mvc.perform(patch(endpoint).with(user(etudiant)).cookie(etudiantCsrf).header("X-XSRF-TOKEN", etudiantCsrf.getValue())
                            .contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.reponseEtudiant").value(decision.name()))
                    .andExpect(jsonPath("$.dateReponseEtudiant").exists());

            mvc.perform(get(location).with(user(enseignant)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.reponseEtudiant").value(decision.name()));
            var stored = reunions.findById(id).orElseThrow();
            assertThat(stored.getReponseEtudiant()).isEqualTo(decision);
            assertThat(stored.getDateReponseEtudiant()).isNotNull();

            ReponseReunion opposite = decision == ReponseReunion.ACCEPTEE
                    ? ReponseReunion.REFUSEE : ReponseReunion.ACCEPTEE;
            mvc.perform(patch(endpoint).with(user(etudiant)).cookie(etudiantCsrf).header("X-XSRF-TOKEN", etudiantCsrf.getValue())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload.replace(decision.name(), opposite.name())))
                    .andExpect(status().isConflict());
        }
    }

    private Cookie csrfCookie(CompteDetails compte, String page) throws Exception {
        Cookie cookie = mvc.perform(get(page).with(user(compte)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertThat(cookie).isNotNull();
        return cookie;
    }

    private CompteDetails compte(String email) {
        return (CompteDetails) comptes.loadUserByUsername(email);
    }
}
