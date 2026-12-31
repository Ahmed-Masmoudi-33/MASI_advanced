package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "reunions")
public class Reunion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime dateHeure;

    private String compteRendu;

    // Nullable pour conserver les réunions déjà présentes en base (null = en attente).
    @Enumerated(EnumType.STRING)
    @Column(name = "reponse_etudiant", length = 16)
    private ReponseReunion reponseEtudiant = ReponseReunion.EN_ATTENTE;

    @Column(name = "date_reponse_etudiant")
    private LocalDateTime dateReponseEtudiant;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    protected Reunion() {
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public void setCompteRendu(String compteRendu) {
        this.compteRendu = compteRendu;
    }

    public ReponseReunion getReponseEtudiant() {
        return reponseEtudiant == null ? ReponseReunion.EN_ATTENTE : reponseEtudiant;
    }

    public LocalDateTime getDateReponseEtudiant() {
        return dateReponseEtudiant;
    }

    public void enregistrerReponse(ReponseReunion reponse, LocalDateTime dateReponse) {
        this.reponseEtudiant = reponse;
        this.dateReponseEtudiant = dateReponse;
    }

    public void reinitialiserReponse() {
        enregistrerReponse(ReponseReunion.EN_ATTENTE, null);
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }
}
