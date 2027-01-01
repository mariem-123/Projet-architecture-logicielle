package tn.iit.gestionstages.dto.type;

/** Statuts d'un stage tels qu'ils sont affichés par l'interface SSR. */
public enum StatutStage implements Badge {

    EN_ATTENTE("En attente", "attente", "bi-hourglass-split"),
    EN_COURS("En cours", "cours", "bi-play-circle"),
    TERMINE("Terminé", "succes", "bi-check-circle"),
    ANNULE("Annulé", "danger", "bi-x-circle");

    private final String libelle;
    private final String couleur;
    private final String icone;

    StatutStage(String libelle, String couleur, String icone) {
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
