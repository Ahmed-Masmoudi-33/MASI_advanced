package tn.iit.gestionstages.service;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class StageService {

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;

    public StageService(
            StageRepository stageRepository,
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            EntrepriseRepository entrepriseRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
    }

    public List<Stage> obtenirTous() {
        return stageRepository.findAll();
    }

    public Stage obtenirParId(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + id));
    }

    @Transactional
    public Stage creer(Stage stage) {
        verifierStage(stage);
        verifierDates(stage);
        verifierStatut(stage);

        Etudiant etudiant = chargerEtudiant(stage.getEtudiant());
        Enseignant enseignant = chargerEnseignant(stage.getEnseignant());
        Entreprise entreprise = chargerEntreprise(stage.getEntreprise());
        verifierStageEnCours(etudiant.getId(), stage.getStatut(), null);

        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        return stageRepository.save(stage);
    }

    @Transactional
    public Stage modifier(Long id, Stage stage) {
        verifierStage(stage);
        Stage stageEnregistre = obtenirParId(id);
        verifierDates(stage);
        verifierStatut(stage);

        Etudiant etudiant = chargerEtudiant(stage.getEtudiant());
        Enseignant enseignant = chargerEnseignant(stage.getEnseignant());
        Entreprise entreprise = chargerEntreprise(stage.getEntreprise());
        verifierStageEnCours(etudiant.getId(), stage.getStatut(), id);

        stageEnregistre.setSujet(stage.getSujet());
        stageEnregistre.setDescription(stage.getDescription());
        stageEnregistre.setAnneeUniversitaire(stage.getAnneeUniversitaire());
        stageEnregistre.setDateDebut(stage.getDateDebut());
        stageEnregistre.setDateFin(stage.getDateFin());
        stageEnregistre.setStatut(stage.getStatut());
        stageEnregistre.setEtudiant(etudiant);
        stageEnregistre.setEnseignant(enseignant);
        stageEnregistre.setEntreprise(entreprise);

        return stageRepository.save(stageEnregistre);
    }

    @Transactional
    public void supprimer(Long id) {
        stageRepository.delete(obtenirParId(id));
    }

    private void verifierStage(Stage stage) {
        if (stage == null) {
            throw new IllegalArgumentException("Le stage est obligatoire.");
        }
    }

    private void verifierDates(Stage stage) {
        if (stage.getDateDebut() == null || stage.getDateFin() == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires.");
        }
        if (!stage.getDateFin().isAfter(stage.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être postérieure à la date de début.");
        }
    }

    private void verifierStatut(Stage stage) {
        if (stage.getStatut() == null) {
            throw new IllegalArgumentException("Le statut du stage est obligatoire.");
        }
    }

    private Etudiant chargerEtudiant(Etudiant etudiant) {
        if (etudiant == null || etudiant.getId() == null) {
            throw new EntityNotFoundException("L'étudiant associé au stage est introuvable.");
        }
        return etudiantRepository.findById(etudiant.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Étudiant introuvable : " + etudiant.getId()));
    }

    private Enseignant chargerEnseignant(Enseignant enseignant) {
        if (enseignant == null || enseignant.getId() == null) {
            throw new EntityNotFoundException("L'enseignant associé au stage est introuvable.");
        }
        return enseignantRepository.findById(enseignant.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Enseignant introuvable : " + enseignant.getId()));
    }

    private Entreprise chargerEntreprise(Entreprise entreprise) {
        if (entreprise == null || entreprise.getId() == null) {
            throw new EntityNotFoundException("L'entreprise associée au stage est introuvable.");
        }
        return entrepriseRepository.findById(entreprise.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Entreprise introuvable : " + entreprise.getId()));
    }

    private void verifierStageEnCours(Long identifiantEtudiant, StatutStage statut, Long identifiantStageIgnore) {
        if (statut != StatutStage.EN_COURS) {
            return;
        }

        boolean autreStageEnCours;
        if (identifiantStageIgnore == null) {
            autreStageEnCours = stageRepository.existsByEtudiant_IdAndStatut(
                    identifiantEtudiant,
                    StatutStage.EN_COURS);
        } else {
            autreStageEnCours = stageRepository.existsByEtudiant_IdAndStatutAndIdNot(
                    identifiantEtudiant,
                    StatutStage.EN_COURS,
                    identifiantStageIgnore);
        }

        if (autreStageEnCours) {
            throw new IllegalStateException(
                    "L'étudiant possède déjà un stage avec le statut EN_COURS.");
        }
    }
}
