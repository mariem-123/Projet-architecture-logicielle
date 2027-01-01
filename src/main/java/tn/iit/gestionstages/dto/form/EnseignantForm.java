package tn.iit.gestionstages.dto.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.dto.view.EnseignantView;

/** Formulaire d'ajout et de modification d'un enseignant encadrant. */
public class EnseignantForm {

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 60, message = "60 caractères maximum.")
    private String prenom;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 60, message = "60 caractères maximum.")
    private String nom;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "Saisissez une adresse e-mail valide, par exemple nom@domaine.tn.")
    @Size(max = 120, message = "120 caractères maximum.")
    private String email;

    @NotBlank(message = "Le numéro de téléphone est obligatoire.")
    @Pattern(regexp = "^\\+?[0-9 ]{8,20}$", message = "Saisissez un numéro valide, par exemple +216 20 123 456.")
    private String telephone;

    @NotBlank(message = "La spécialité est obligatoire.")
    @Size(max = 100, message = "100 caractères maximum.")
    private String specialite;

    @NotBlank(message = "Le département est obligatoire.")
    @Size(max = 100, message = "100 caractères maximum.")
    private String departement;

    /** Pré-remplit le formulaire de modification à partir des données affichées. */
    public static EnseignantForm depuis(EnseignantView enseignant) {
        EnseignantForm form = new EnseignantForm();
        form.setPrenom(enseignant.prenom());
        form.setNom(enseignant.nom());
        form.setEmail(enseignant.email());
        form.setTelephone(enseignant.telephone());
        form.setSpecialite(enseignant.specialite());
        form.setDepartement(enseignant.departement());
        return form;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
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

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }
}
