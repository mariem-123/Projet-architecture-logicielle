package tn.iit.gestionstages.dto.view;

/** Enseignant encadrant tel qu'il est affiché. */
public record EnseignantView(
        Long id,
        String prenom,
        String nom,
        String email,
        String telephone,
        String specialite,
        String departement) {
    public String nomComplet() {
        return prenom + " " + nom;
    }

    /** Initiales affichées dans la pastille de profil. */
    public String initiales() {
        return ("" + prenom.charAt(0) + nom.charAt(0)).toUpperCase();
    }
}
