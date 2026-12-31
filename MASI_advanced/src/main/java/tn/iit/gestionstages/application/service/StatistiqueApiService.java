package tn.iit.gestionstages.application.service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.application.dto.response.StatistiquesResponse;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutAvancement;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Agrège les données à partir des services métier de l'étudiant 3.
 * Pour le mini-projet, aucun nouveau repository ni modification du schéma.
 */
@Service
@Transactional(readOnly = true)
public class StatistiqueApiService {
    private final EtudiantService etudiants;
    private final EnseignantService enseignants;
    private final EntrepriseService entreprises;
    private final StageService stages;
    private final ReunionService reunions;
    private final ObservationService observations;
    private final AvancementService avancements;
    private final LivrableService livrables;

    public StatistiqueApiService(EtudiantService etudiants, EnseignantService enseignants,
                                 EntrepriseService entreprises, StageService stages,
                                 ReunionService reunions, ObservationService observations,
                                 AvancementService avancements, LivrableService livrables) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.stages = stages;
        this.reunions = reunions;
        this.observations = observations;
        this.avancements = avancements;
        this.livrables = livrables;
    }

    public StatistiquesResponse obtenirStatistiques() {
        List<Stage> tousStages = stages.obtenirTous();
        List<Avancement> tousAvancements = avancements.obtenirTous();

        Map<StatutStage, Long> parStatutStage = new EnumMap<>(StatutStage.class);
        for (StatutStage statut : StatutStage.values()) {
            parStatutStage.put(statut, 0L);
        }

        Map<String, Long> parAnnee = new TreeMap<>();
        for (Stage stage : tousStages) {
            parStatutStage.merge(stage.getStatut(), 1L, Long::sum);
            parAnnee.merge(stage.getAnneeUniversitaire(), 1L, Long::sum);
        }

        Map<StatutAvancement, Long> parStatutAvancement = new EnumMap<>(StatutAvancement.class);
        for (StatutAvancement statut : StatutAvancement.values()) {
            parStatutAvancement.put(statut, 0L);
        }
        for (Avancement avancement : tousAvancements) {
            parStatutAvancement.merge(avancement.getStatut(), 1L, Long::sum);
        }

        // Pourcentage sur tous les stages, y compris les stages annulés. Zéro si aucun stage.
        double tauxTermines = tousStages.isEmpty() ? 0.0
                : Math.round(10000.0 * parStatutStage.get(StatutStage.TERMINE) / tousStages.size()) / 100.0;

        return new StatistiquesResponse(
                etudiants.obtenirTous().size(),
                enseignants.obtenirTous().size(),
                entreprises.obtenirToutes().size(),
                tousStages.size(),
                reunions.obtenirToutes().size(),
                observations.obtenirToutes().size(),
                tousAvancements.size(),
                livrables.obtenirTous().size(),
                parStatutStage, parAnnee, parStatutAvancement, tauxTermines);
    }
}
