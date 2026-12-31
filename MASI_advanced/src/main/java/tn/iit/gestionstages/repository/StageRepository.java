package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {

    boolean existsByEtudiant_IdAndStatut(Long etudiantId, StatutStage statut);

    boolean existsByEtudiant_IdAndStatutAndIdNot(
            Long etudiantId,
            StatutStage statut,
            Long stageId);
}
