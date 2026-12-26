package tn.iit.gestionstages.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.test.util.ReflectionTestUtils;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutAvancement;
import tn.iit.gestionstages.entity.StatutStage;

final class DonneesServiceTest {

    private DonneesServiceTest() {
    }

    static Etudiant etudiant(String email) {
        Etudiant etudiant = BeanUtils.instantiateClass(Etudiant.class);
        etudiant.setNom("Nom test");
        etudiant.setPrenom("Prenom test");
        etudiant.setEmail(email);
        return etudiant;
    }

    static Enseignant enseignant(String email) {
        Enseignant enseignant = BeanUtils.instantiateClass(Enseignant.class);
        enseignant.setNom("Nom enseignant");
        enseignant.setPrenom("Prenom enseignant");
        enseignant.setEmail(email);
        return enseignant;
    }

    static Entreprise entreprise(String email) {
        Entreprise entreprise = BeanUtils.instantiateClass(Entreprise.class);
        entreprise.setNom("Entreprise test");
        entreprise.setAdresse("Adresse test");
        entreprise.setTelephone("12345678");
        entreprise.setEmail(email);
        return entreprise;
    }

    static Stage stage(Etudiant etudiant, Enseignant enseignant, Entreprise entreprise) {
        Stage stage = BeanUtils.instantiateClass(Stage.class);
        stage.setSujet("Sujet test");
        stage.setDescription("Description test");
        stage.setAnneeUniversitaire("2025-2026");
        stage.setDateDebut(LocalDate.of(2025, 9, 1));
        stage.setDateFin(LocalDate.of(2026, 1, 31));
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        return stage;
    }

    static Reunion reunion(Stage stage) {
        Reunion reunion = BeanUtils.instantiateClass(Reunion.class);
        reunion.setDateHeure(LocalDateTime.of(2025, 10, 1, 10, 0));
        reunion.setStage(stage);
        return reunion;
    }

    static Observation observation(Stage stage) {
        Observation observation = BeanUtils.instantiateClass(Observation.class);
        observation.setContenu("Observation test");
        observation.setDateObservation(LocalDate.of(2025, 10, 2));
        observation.setStage(stage);
        return observation;
    }

    static Avancement avancement(Stage stage) {
        Avancement avancement = BeanUtils.instantiateClass(Avancement.class);
        avancement.setDescription("Avancement test");
        avancement.setDateDeclaration(LocalDate.of(2025, 10, 3));
        avancement.setStatut(StatutAvancement.EN_COURS);
        avancement.setStage(stage);
        return avancement;
    }

    static Livrable livrable(Stage stage) {
        Livrable livrable = BeanUtils.instantiateClass(Livrable.class);
        livrable.setTitre("Livrable test");
        livrable.setDescription("Description facultative");
        livrable.setLien("https://example.test/livrable");
        livrable.setDateDepot(LocalDate.of(2025, 10, 4));
        livrable.setStage(stage);
        return livrable;
    }

    static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
