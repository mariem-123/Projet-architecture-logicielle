package tn.iit.gestionstages.dto.form;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import tn.iit.gestionstages.dto.type.StatutRecommandation;
import tn.iit.gestionstages.dto.type.TypeObservation;
import tn.iit.gestionstages.dto.view.ObservationView;

/** Formulaire commun aux observations et aux recommandations. */
public class ObservationForm {

    @NotNull(message = "Le type est obligatoire.")
    private TypeObservation type = TypeObservation.OBSERVATION;

    @NotNull(message = "Sélectionnez l'étudiant concerné.")
    private Long etudiantId;

    @NotNull(message = "Sélectionnez l'enseignant encadrant.")
    private Long enseignantId;

    @NotNull(message = "La date est obligatoire.")
    @PastOrPresent(message = "La date ne peut pas être dans le futur.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @NotBlank(message = "La description est obligatoire.")
    @Size(max = 2000, message = "2000 caractères maximum.")
    private String description;

    /** Renseigné uniquement pour une recommandation. */
    private StatutRecommandation statutRecommandation;

    /** Pré-remplit le formulaire de modification à partir des données affichées. */
    public static ObservationForm depuis(ObservationView observation) {
        ObservationForm form = new ObservationForm();
        form.setType(observation.type());
        form.setEtudiantId(observation.etudiantId());
        form.setEnseignantId(observation.enseignantId());
        form.setDate(observation.date());
        form.setDescription(observation.description());
        form.setStatutRecommandation(observation.statutRecommandation());
        return form;
    }

    @AssertTrue(message = "Sélectionnez le statut de la recommandation.")
    public boolean isStatutCoherent() {
        return type != TypeObservation.RECOMMANDATION || statutRecommandation != null;
    }

    public TypeObservation getType() {
        return type;
    }

    public void setType(TypeObservation type) {
        this.type = type;
    }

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

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public StatutRecommandation getStatutRecommandation() {
        return statutRecommandation;
    }

    public void setStatutRecommandation(StatutRecommandation statutRecommandation) {
        this.statutRecommandation = statutRecommandation;
    }
}
