package tn.iit.gestionstages.service;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.ReponseReunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class ReunionService {

    private final ReunionRepository reunionRepository;
    private final StageRepository stageRepository;

    public ReunionService(ReunionRepository reunionRepository, StageRepository stageRepository) {
        this.reunionRepository = reunionRepository;
        this.stageRepository = stageRepository;
    }

    public List<Reunion> obtenirToutes() {
        return reunionRepository.findAll();
    }

    public Reunion obtenirParId(Long id) {
        return reunionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Réunion introuvable : " + id));
    }

    @Transactional
    public Reunion creer(Reunion reunion) {
        verifierReunion(reunion);
        reunion.setStage(chargerStage(reunion.getStage()));
        reunion.reinitialiserReponse();
        return reunionRepository.save(reunion);
    }

    @Transactional
    public Reunion modifier(Long id, Reunion reunion) {
        verifierReunion(reunion);
        Reunion reunionEnregistree = obtenirPourModification(id);
        Stage stage = chargerStage(reunion.getStage());
        // Un changement du créneau ou du destinataire exige une nouvelle réponse.
        if (!Objects.equals(reunionEnregistree.getDateHeure(), reunion.getDateHeure())
                || !Objects.equals(reunionEnregistree.getStage().getId(), stage.getId())) {
            reunionEnregistree.reinitialiserReponse();
        }

        reunionEnregistree.setDateHeure(reunion.getDateHeure());
        reunionEnregistree.setCompteRendu(reunion.getCompteRendu());
        reunionEnregistree.setStage(stage);
        return reunionRepository.save(reunionEnregistree);
    }

    @Transactional
    public Reunion repondre(Long id, Long etudiantId, ReponseReunion reponse, LocalDateTime dateHeure) {
        if (reponse != ReponseReunion.ACCEPTEE && reponse != ReponseReunion.REFUSEE) {
            throw new IllegalArgumentException("Choisissez d'accepter ou de refuser la réunion.");
        }
        Reunion reunion = obtenirPourModification(id);
        if (etudiantId == null || !Objects.equals(reunion.getStage().getEtudiant().getId(), etudiantId)) {
            throw new AccessDeniedException("Seul l'étudiant concerné peut répondre à cette réunion.");
        }
        if (!Objects.equals(reunion.getDateHeure(), dateHeure)) {
            throw new IllegalStateException("Le créneau a changé. Actualisez la page avant de répondre.");
        }

        ReponseReunion actuelle = reunion.getReponseEtudiant();
        if (actuelle == reponse) {
            return reunion; // Une répétition de la même action ne crée pas de nouvelle réponse.
        }
        if (actuelle != ReponseReunion.EN_ATTENTE) {
            throw new IllegalStateException("Vous avez déjà répondu à cette réunion.");
        }
        reunion.enregistrerReponse(reponse, LocalDateTime.now());
        return reunionRepository.save(reunion);
    }

    @Transactional
    public void supprimer(Long id) {
        reunionRepository.delete(obtenirParId(id));
    }

    private Reunion obtenirPourModification(Long id) {
        return reunionRepository.trouverPourModification(id)
                .orElseThrow(() -> new EntityNotFoundException("Réunion introuvable : " + id));
    }

    private void verifierReunion(Reunion reunion) {
        if (reunion == null) {
            throw new IllegalArgumentException("La réunion est obligatoire.");
        }
        if (reunion.getDateHeure() == null) {
            throw new IllegalArgumentException("La date et l'heure de la réunion sont obligatoires.");
        }
    }

    private Stage chargerStage(Stage stage) {
        if (stage == null || stage.getId() == null) {
            throw new EntityNotFoundException("Le stage associé à la réunion est introuvable.");
        }
        return stageRepository.findById(stage.getId())
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stage.getId()));
    }
}
