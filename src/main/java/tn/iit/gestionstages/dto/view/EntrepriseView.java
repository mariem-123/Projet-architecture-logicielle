package tn.iit.gestionstages.dto.view;

/** Entreprise d'accueil telle qu'elle est affichée. */
public record EntrepriseView(
        Long id,
        String nom,
        String secteur,
        String adresse,
        String ville,
        String email,
        String telephone,
        String siteWeb,
        String responsable) {
}
