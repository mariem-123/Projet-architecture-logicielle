package tn.iit.gestionstages.dto.form;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import tn.iit.gestionstages.dto.type.StatutLivrable;
import tn.iit.gestionstages.dto.view.LivrableView;

/** Formulaire de dépôt d'un livrable : nom de fichier et/ou lien externe. */
public class LivrableForm {

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 150, message = "150 caractères maximum.")
    private String titre;

    @NotNull(message = "Sélectionnez le stage concerné.")
    private Long stageId;

    @Size(max = 1000, message = "1000 caractères maximum.")
    private String description;

    @NotNull(message = "La date de soumission est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateSoumission;

    @Size(max = 150, message = "150 caractères maximum.")
    private String nomFichier;

    @Pattern(regexp = "^https?://\\S+$", message = "Le lien doit commencer par http:// ou https://.")
    @Size(max = 300, message = "300 caractères maximum.")
    private String url;

    @NotNull(message = "Sélectionnez un statut.")
    private StatutLivrable statut = StatutLivrable.SOUMIS;

    /** Pré-remplit le formulaire de modification à partir des données affichées. */
    public static LivrableForm depuis(LivrableView livrable) {
        LivrableForm form = new LivrableForm();
        form.setTitre(livrable.titre());
        form.setStageId(livrable.stageId());
        form.setDescription(livrable.description());
        form.setDateSoumission(livrable.dateSoumission());
        form.setNomFichier(livrable.nomFichier());
        form.setUrl(livrable.url());
        form.setStatut(livrable.statut());
        return form;
    }

    @AssertTrue(message = "Indiquez au moins un nom de fichier ou un lien externe.")
    public boolean isReferencePresente() {
        return nomFichier != null || url != null;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateSoumission() {
        return dateSoumission;
    }

    public void setDateSoumission(LocalDate dateSoumission) {
        this.dateSoumission = dateSoumission;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public void setNomFichier(String nomFichier) {
        this.nomFichier = nomFichier;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public StatutLivrable getStatut() {
        return statut;
    }

    public void setStatut(StatutLivrable statut) {
        this.statut = statut;
    }
}
