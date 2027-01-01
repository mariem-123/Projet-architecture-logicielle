package tn.iit.gestionstages.dto.form;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import tn.iit.gestionstages.dto.type.StatutReunion;
import tn.iit.gestionstages.dto.view.ReunionView;

/** Formulaire de planification et de modification d'une réunion de suivi. */
public class ReunionForm {

    @NotNull(message = "Sélectionnez le stage concerné.")
    private Long stageId;

    @NotBlank(message = "Le sujet est obligatoire.")
    @Size(max = 150, message = "150 caractères maximum.")
    private String sujet;

    @NotNull(message = "La date et l'heure sont obligatoires.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateHeure;

    @NotBlank(message = "Le lieu est obligatoire.")
    @Size(max = 150, message = "150 caractères maximum.")
    private String lieu;

    @NotNull(message = "Sélectionnez un statut.")
    private StatutReunion statut = StatutReunion.PLANIFIEE;

    @Size(max = 2000, message = "2000 caractères maximum.")
    private String notes;

    /** Pré-remplit le formulaire de modification à partir des données affichées. */
    public static ReunionForm depuis(ReunionView reunion) {
        ReunionForm form = new ReunionForm();
        form.setStageId(reunion.stageId());
        form.setSujet(reunion.sujet());
        form.setDateHeure(reunion.dateHeure());
        form.setLieu(reunion.lieu());
        form.setStatut(reunion.statut());
        form.setNotes(reunion.notes());
        return form;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public StatutReunion getStatut() {
        return statut;
    }

    public void setStatut(StatutReunion statut) {
        this.statut = statut;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
