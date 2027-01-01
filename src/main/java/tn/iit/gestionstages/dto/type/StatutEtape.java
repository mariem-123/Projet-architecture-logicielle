package tn.iit.gestionstages.dto.type;

/** État d'une étape (jalon) du stage. */
public enum StatutEtape implements Badge {

    A_VENIR("À venir", "neutre", "bi-circle"),
    EN_COURS("En cours", "cours", "bi-play-circle"),
    VALIDEE("Validée", "succes", "bi-check-circle");

    private final String libelle;
    private final String couleur;
    private final String icone;

    StatutEtape(String libelle, String couleur, String icone) {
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
