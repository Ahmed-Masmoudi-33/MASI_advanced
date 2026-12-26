package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;

class BeanValidationTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();

    @AfterAll
    static void fermerFactory() {
        FACTORY.close();
    }

    @Test
    void verifieEmailEtChampsObligatoiresDesPersonnes() {
        Etudiant etudiant = DonneesServiceTest.etudiant("email-invalide");
        etudiant.setNom(" ");
        assertThat(proprietesEnErreur(etudiant)).contains("email", "nom");
        etudiant.setEmail("");
        assertThat(proprietesEnErreur(etudiant)).contains("email");

        Enseignant enseignant = DonneesServiceTest.enseignant("enseignant@");
        assertThat(proprietesEnErreur(enseignant)).contains("email");

        Entreprise entreprise = DonneesServiceTest.entreprise("entreprise@");
        entreprise.setTelephone("");
        assertThat(proprietesEnErreur(entreprise)).contains("email", "telephone");
    }

    @Test
    void verifieChampsObligatoiresDuStage() {
        Stage stage = DonneesServiceTest.stage(
                DonneesServiceTest.etudiant("stage-e@example.test"),
                DonneesServiceTest.enseignant("stage-p@example.test"),
                DonneesServiceTest.entreprise("stage-c@example.test"));
        stage.setSujet("");
        stage.setDateDebut(null);
        stage.setStatut(null);
        stage.setEtudiant(null);

        assertThat(proprietesEnErreur(stage))
                .contains("sujet", "dateDebut", "statut", "etudiant");
    }

    @Test
    void verifieChampsObligatoiresDesElementsDeSuivi() {
        Reunion reunion = DonneesServiceTest.reunion(null);
        reunion.setDateHeure(null);
        assertThat(proprietesEnErreur(reunion)).contains("dateHeure", "stage");

        Observation observation = DonneesServiceTest.observation(null);
        observation.setContenu(" ");
        observation.setDateObservation(null);
        assertThat(proprietesEnErreur(observation)).contains("contenu", "dateObservation", "stage");

        Avancement avancement = DonneesServiceTest.avancement(null);
        avancement.setDescription("");
        avancement.setDateDeclaration(null);
        avancement.setStatut(null);
        assertThat(proprietesEnErreur(avancement))
                .contains("description", "dateDeclaration", "statut", "stage");
    }

    @Test
    void verifieTitreLienEtDateDuLivrable() {
        Livrable livrable = DonneesServiceTest.livrable(null);
        livrable.setTitre("");
        livrable.setLien("ftp://example.test/fichier");
        livrable.setDateDepot(null);

        assertThat(proprietesEnErreur(livrable))
                .contains("titre", "lien", "dateDepot", "stage");
    }

    private Set<String> proprietesEnErreur(Object entite) {
        return VALIDATOR.validate(entite).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
