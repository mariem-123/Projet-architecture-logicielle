package tn.iit.gestionstages.controller.web.support;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Aide à la recherche dans les listes, sans tenir compte des majuscules ni des accents. */
public final class Recherche {

    private Recherche() {
    }

    /** Vrai si la recherche est vide ou si tous ses mots se trouvent dans les valeurs. */
    public static boolean contient(String recherche, String... valeurs) {
        if (recherche == null) {
            return true;
        }
        String texte = normaliser(String.join(" ", Arrays.stream(valeurs).filter(Objects::nonNull).toList()));
        return Arrays.stream(normaliser(recherche).trim().split("\\s+")).allMatch(texte::contains);
    }

    /** Vrai si aucun filtre n'est choisi ou si la valeur correspond. */
    public static boolean egal(Object filtre, Object valeur) {
        return filtre == null || filtre.equals(valeur);
    }

    /** Filtres de la page, dans l'ordre : nom, valeur, nom, valeur... Une valeur peut être nulle. */
    public static Map<String, Object> filtres(Object... nomsEtValeurs) {
        Map<String, Object> filtres = new LinkedHashMap<>();
        for (int i = 0; i < nomsEtValeurs.length; i += 2) {
            filtres.put((String) nomsEtValeurs[i], nomsEtValeurs[i + 1]);
        }
        return filtres;
    }

    private static String normaliser(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.FRENCH);
    }
}
