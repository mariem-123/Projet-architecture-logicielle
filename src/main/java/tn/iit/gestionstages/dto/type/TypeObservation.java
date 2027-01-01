package tn.iit.gestionstages.dto.type;

/** Distingue une simple observation d'une recommandation à suivre. */
public enum TypeObservation implements Badge {

    OBSERVATION("Observation", "neutre", "bi-eye"),
    RECOMMANDATION("Recommandation", "cours", "bi-lightbulb");

    private final String libelle;
    private final String couleur;
    private final String icone;

    TypeObservation(String libelle, String couleur, String icone) {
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
