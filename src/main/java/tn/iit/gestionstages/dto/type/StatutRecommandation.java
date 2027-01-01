package tn.iit.gestionstages.dto.type;

/** État d'avancement d'une recommandation. */
public enum StatutRecommandation implements Badge {

    A_TRAITER("À traiter", "attente", "bi-hourglass-split"),
    EN_COURS("En cours", "cours", "bi-play-circle"),
    APPLIQUEE("Appliquée", "succes", "bi-check-circle");

    private final String libelle;
    private final String couleur;
    private final String icone;

    StatutRecommandation(String libelle, String couleur, String icone) {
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
