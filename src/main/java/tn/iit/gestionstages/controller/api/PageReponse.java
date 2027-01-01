package tn.iit.gestionstages.controller.api;

import java.util.List;

/** Page de résultats renvoyée par l'API. La première page porte le numéro 1. */
public record PageReponse<T>(List<T> contenu, int page, int taille, int totalElements, int totalPages) {

    static final int TAILLE_MAX = 100;

    static <T> PageReponse<T> de(List<T> elements, int page, int taille) {
        int tailleRetenue = Math.min(Math.max(taille, 1), TAILLE_MAX);
        int totalPages = Math.max(1, (elements.size() + tailleRetenue - 1) / tailleRetenue);
        int numero = Math.min(Math.max(page, 1), totalPages);
        int debut = (numero - 1) * tailleRetenue;
        int fin = Math.min(debut + tailleRetenue, elements.size());
        return new PageReponse<>(elements.subList(debut, fin), numero, tailleRetenue, elements.size(), totalPages);
    }
}
