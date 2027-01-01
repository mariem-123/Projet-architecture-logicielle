package tn.iit.gestionstages.dto.view;

import tn.iit.gestionstages.dto.type.StatutStage;

/** Étudiant tel qu'il est affiché. {@code statutStage} vaut {@code null} si l'étudiant n'a aucun stage. */
public record EtudiantView(
        Long id,
        String prenom,
        String nom,
        String email,
        String telephone,
        String numeroEtudiant,
        String specialite,
        String niveau,
        StatutStage statutStage) {
    public String nomComplet() {
        return prenom + " " + nom;
    }

    /** Initiales affichées dans la pastille de profil. */
    public String initiales() {
        return ("" + prenom.charAt(0) + nom.charAt(0)).toUpperCase();
    }
}
