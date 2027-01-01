package tn.iit.gestionstages.dto.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Déclaration de l'avancement d'un stage. */
public class AvancementForm {

    @NotNull(message = "Indiquez l'avancement.")
    @Min(value = 0, message = "La valeur minimale est 0 %.")
    @Max(value = 100, message = "La valeur maximale est 100 %.")
    private Integer progression;

    @NotBlank(message = "Décrivez le travail réalisé.")
    @Size(max = 500, message = "500 caractères maximum.")
    private String commentaire;

    public Integer getProgression() {
        return progression;
    }

    public void setProgression(Integer progression) {
        this.progression = progression;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
