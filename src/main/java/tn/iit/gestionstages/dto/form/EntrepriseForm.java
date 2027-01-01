package tn.iit.gestionstages.dto.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.dto.view.EntrepriseView;

/** Formulaire d'ajout et de modification d'une entreprise d'accueil. */
public class EntrepriseForm {

    @NotBlank(message = "Le nom de l'entreprise est obligatoire.")
    @Size(max = 100, message = "100 caractères maximum.")
    private String nom;

    @NotBlank(message = "Le secteur d'activité est obligatoire.")
    @Size(max = 100, message = "100 caractères maximum.")
    private String secteur;

    @NotBlank(message = "L'adresse est obligatoire.")
    @Size(max = 200, message = "200 caractères maximum.")
    private String adresse;

    @NotBlank(message = "La ville est obligatoire.")
    @Size(max = 60, message = "60 caractères maximum.")
    private String ville;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "Saisissez une adresse e-mail valide, par exemple nom@domaine.tn.")
    @Size(max = 120, message = "120 caractères maximum.")
    private String email;

    @NotBlank(message = "Le numéro de téléphone est obligatoire.")
    @Pattern(regexp = "^\\+?[0-9 ]{8,20}$", message = "Saisissez un numéro valide, par exemple +216 20 123 456.")
    private String telephone;

    @Pattern(regexp = "^https?://\\S+$", message = "Le lien doit commencer par http:// ou https://.")
    @Size(max = 300, message = "300 caractères maximum.")
    private String siteWeb;

    @NotBlank(message = "Le nom du responsable est obligatoire.")
    @Size(max = 100, message = "100 caractères maximum.")
    private String responsable;

    /** Pré-remplit le formulaire de modification à partir des données affichées. */
    public static EntrepriseForm depuis(EntrepriseView entreprise) {
        EntrepriseForm form = new EntrepriseForm();
        form.setNom(entreprise.nom());
        form.setSecteur(entreprise.secteur());
        form.setAdresse(entreprise.adresse());
        form.setVille(entreprise.ville());
        form.setEmail(entreprise.email());
        form.setTelephone(entreprise.telephone());
        form.setSiteWeb(entreprise.siteWeb());
        form.setResponsable(entreprise.responsable());
        return form;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSecteur() {
        return secteur;
    }

    public void setSecteur(String secteur) {
        this.secteur = secteur;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getSiteWeb() {
        return siteWeb;
    }

    public void setSiteWeb(String siteWeb) {
        this.siteWeb = siteWeb;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }
}
