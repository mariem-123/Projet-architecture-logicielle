package tn.iit.gestionstages.dto.type;

/** Statuts d'une réunion de suivi. */
public enum StatutReunion implements Badge {

    PLANIFIEE("Planifiée", "cours", "bi-calendar-event"),
    REALISEE("Réalisée", "succes", "bi-check-circle"),
    ANNULEE("Annulée", "danger", "bi-x-circle");

    private final String libelle;
    private final String couleur;
    private final String icone;

    StatutReunion(String libelle, String couleur, String icone) {
        this.libelle = libelle;
        this.couleur = couleur;
        this.icone = icone;
    }

    @Override
    public String getLibelle() {
        return libelle;
    }

    @Override
    public String getCouleur() {
        return couleur;
    }

    @Override
    public String getIcone() {
        return icone;
    }
}
