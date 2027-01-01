package tn.iit.gestionstages.dto.form;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.view.StageView;

/** Formulaire d'ajout et de modification d'un stage. */
public class StageForm {

    @NotBlank(message = "Le titre du stage est obligatoire.")
    @Size(max = 150, message = "150 caractères maximum.")
    private String titre;

    @NotNull(message = "Sélectionnez l'étudiant.")
    private Long etudiantId;

    @NotNull(message = "Sélectionnez l'entreprise d'accueil.")
    private Long entrepriseId;

    /** Facultatif : l'encadrant peut être désigné plus tard depuis la page Affectations. */
    private Long enseignantId;

    @NotNull(message = "La date de début est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFin;

    @NotBlank(message = "La description est obligatoire.")
    @Size(max = 2000, message = "2000 caractères maximum.")
    private String description;

    @NotNull(message = "Sélectionnez un statut.")
    private StatutStage statut = StatutStage.EN_ATTENTE;

    /** Pré-remplit le formulaire de modification à partir des données affichées. */
    public static StageForm depuis(StageView stage) {
        StageForm form = new StageForm();
        form.setTitre(stage.titre());
        form.setEtudiantId(stage.etudiantId());
        form.setEntrepriseId(stage.entrepriseId());
        form.setEnseignantId(stage.enseignantId());
        form.setDateDebut(stage.dateDebut());
        form.setDateFin(stage.dateFin());
        form.setDescription(stage.description());
        form.setStatut(stage.statut());
        return form;
    }

    /** Règle portant sur deux champs : l'erreur est affichée sous la date de fin. */
    @AssertTrue(message = "La date de fin doit être postérieure à la date de début.")
    public boolean isPeriodeValide() {
        return dateDebut == null || dateFin == null || dateFin.isAfter(dateDebut);
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }

    public Long getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(Long enseignantId) {
        this.enseignantId = enseignantId;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }
}
