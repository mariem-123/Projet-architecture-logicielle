package tn.iit.gestionstages.controller.api;

import java.util.List;
import java.util.Map;

/** Valeurs proposées par les listes déroulantes et libellés français des statuts. */
public record ReferentielReponse(List<String> specialites, List<String> niveaux, List<String> departements,
                                 Map<String, List<Statut>> statuts) {

    public record Statut(String valeur, String libelle, String couleur, String icone) {
    }
}
