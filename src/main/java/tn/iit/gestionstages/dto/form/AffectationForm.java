package tn.iit.gestionstages.dto.form;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

import org.springframework.format.annotation.DateTimeFormat;

/** Formulaire d'affectation d'un enseignant encadrant à un étudiant pour un stage. */
public class AffectationForm {

    @NotNull(message = "Sélectionnez l'étudiant.")
    private Long etudiantId;

    @NotNull(message = "Sélectionnez l'enseignant encadrant.")
    private Long enseignantId;

    @NotNull(message = "Sélectionnez le stage.")
    private Long stageId;

    @NotNull(message = "La date d'affectation est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateAffectation;

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public Long getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(Long enseignantId) {
        this.enseignantId = enseignantId;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }

    public LocalDate getDateAffectation() {
        return dateAffectation;
    }

    public void setDateAffectation(LocalDate dateAffectation) {
        this.dateAffectation = dateAffectation;
    }
}
