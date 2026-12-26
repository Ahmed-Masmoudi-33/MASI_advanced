package tn.iit.gestionstages.application.dto.response;

import java.util.Map;
import tn.iit.gestionstages.entity.StatutAvancement;
import tn.iit.gestionstages.entity.StatutStage;

/** Indicateurs globaux de la plateforme au moment de la consultation. */
public record StatistiquesResponse(
        long totalEtudiants,
        long totalEnseignants,
        long totalEntreprises,
        long totalStages,
        long totalReunions,
        long totalObservations,
        long totalAvancements,
        long totalLivrables,
        Map<StatutStage, Long> stagesParStatut,
        Map<String, Long> stagesParAnneeUniversitaire,
        Map<StatutAvancement, Long> avancementsParStatut,
        double tauxStagesTermines
) {}
