package tn.iit.gestionstages.dto.view;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Une page de résultats, avec de quoi construire les liens de pagination
 * sans perdre la recherche ni les filtres en cours.
 */
public record PageView<T>(List<T> contenu, int numero, int totalPages, int totalElements,
                          int premier, String chemin, Map<String, Object> filtres) {

    public static final int TAILLE = 8;

    /** Découpe la liste ; un numéro de page hors limites est ramené à la page valide la plus proche. */
    public static <T> PageView<T> de(List<T> elements, int page, String chemin, Map<String, Object> filtres) {
        int totalPages = Math.max(1, (elements.size() + TAILLE - 1) / TAILLE);
        int numero = Math.min(Math.max(page, 1), totalPages);
        int debut = (numero - 1) * TAILLE;
        int fin = Math.min(debut + TAILLE, elements.size());
        return new PageView<>(elements.subList(debut, fin), numero, totalPages, elements.size(),
                debut + 1, chemin, filtres);
    }

    public int dernier() {
        return premier + contenu.size() - 1;
    }

    /** Vrai si au moins un filtre est renseigné : adapte le message d'une liste vide. */
    public boolean filtree() {
        return filtres.values().stream().anyMatch(valeur -> valeur != null);
    }

    public String url(int page) {
        StringBuilder url = new StringBuilder(chemin).append("?page=").append(page);
        filtres.forEach((nom, valeur) -> {
            if (valeur != null) {
                url.append('&').append(nom).append('=')
                        .append(URLEncoder.encode(valeur.toString(), StandardCharsets.UTF_8));
            }
        });
        return url.toString();
    }
}
