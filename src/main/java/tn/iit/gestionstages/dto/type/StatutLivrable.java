package tn.iit.gestionstages.dto.type;

/** Statuts de dépôt d'un livrable. */
public enum StatutLivrable implements Badge {

    SOUMIS("Soumis", "cours", "bi-send-check"),
    A_CORRIGER("À corriger", "attente", "bi-pencil-square"),
    VALIDE("Validé", "succes", "bi-check-circle");

    private final String libelle;
    private final String couleur;
    private final String icone;

    StatutLivrable(String libelle, String couleur, String icone) {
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
