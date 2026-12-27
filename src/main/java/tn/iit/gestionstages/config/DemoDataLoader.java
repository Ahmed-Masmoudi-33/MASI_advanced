package tn.iit.gestionstages.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.FabriqueAvancementsLivrables;
import tn.iit.gestionstages.entity.FabriqueEntites;
import tn.iit.gestionstages.entity.FabriqueStages;
import tn.iit.gestionstages.entity.FabriqueSuivi;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutAvancement;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.CompteService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DemoDataLoader implements ApplicationRunner {

    private final CompteService compteService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final StageService stageService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final AvancementService avancementService;
    private final LivrableService livrableService;

    public DemoDataLoader(
            CompteService compteService,
            EtudiantService etudiantService,
            EnseignantService enseignantService,
            EntrepriseService entrepriseService,
            StageService stageService,
            ReunionService reunionService,
            ObservationService observationService,
            AvancementService avancementService,
            LivrableService livrableService) {
        this.compteService = compteService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
        this.reunionService = reunionService;
        this.observationService = observationService;
        this.avancementService = avancementService;
        this.livrableService = livrableService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (compteService.existeParEmail("admin@demo.local")) {
            return;
        }

        compteService.creerAdmin("admin@demo.local", "Admin123!");

        Etudiant e1 = etudiantService.creer(
                FabriqueEntites.etudiant("Ben Ali", "Amine", "amine.benali@demo.local"));
        Etudiant e2 = etudiantService.creer(
                FabriqueEntites.etudiant("Trabelsi", "Sara", "sara.trabelsi@demo.local"));
        compteService.creerPourEtudiant(e1, "Etudiant123!");
        compteService.creerPourEtudiant(e2, "Etudiant123!");

        Enseignant ens1 = enseignantService.creer(
                FabriqueEntites.enseignant("Zayani", "Mohamed", "m.zayani@demo.local"));
        Enseignant ens2 = enseignantService.creer(
                FabriqueEntites.enseignant("Karray", "Leila", "l.karray@demo.local"));
        compteService.creerPourEnseignant(ens1, "Enseignant123!");
        compteService.creerPourEnseignant(ens2, "Enseignant123!");

        Entreprise ent = entrepriseService.creer(FabriqueEntites.entreprise(
                "TechNova", "Avenue Habib Bourguiba, Tunis", "+21671123456", "contact@technova.demo"));

        Stage stage = stageService.creer(FabriqueStages.creer(
                "Plateforme de suivi des stages",
                "Application Spring Boot de gestion pédagogique des stages.",
                "2026-2027",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 6, 30),
                StatutStage.EN_COURS,
                e1,
                ens1,
                ent));

        stageService.creer(FabriqueStages.creer(
                "Analyse de données RH",
                "Tableau de bord RH pour une PME.",
                "2026-2027",
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31),
                StatutStage.PLANIFIE,
                e2,
                ens2,
                ent));

        reunionService.creer(FabriqueSuivi.reunion(
                stage, LocalDateTime.of(2026, 3, 10, 10, 0), "Point de démarrage."));
        observationService.creer(FabriqueSuivi.observation(
                stage, LocalDate.of(2026, 3, 12), "Bon démarrage, clarifier le backlog."));
        avancementService.creer(FabriqueAvancementsLivrables.avancement(
                stage, "Maquette des écrans admin", LocalDate.of(2026, 3, 15), StatutAvancement.EN_ATTENTE));
        livrableService.creer(FabriqueAvancementsLivrables.livrable(
                stage, "Cahier des charges", "Version initiale",
                "https://example.com/cdc-stages.pdf", LocalDate.of(2026, 3, 8)));
    }
}
