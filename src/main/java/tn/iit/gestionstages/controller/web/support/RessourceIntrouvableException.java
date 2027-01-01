package tn.iit.gestionstages.controller.web.support;

import java.util.function.Supplier;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Provoque l'affichage de la page templates/error/404.html. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }

    /** Usage : {@code provider.trouver(id).orElseThrow(introuvable("Étudiant", id))}. */
    public static Supplier<RessourceIntrouvableException> introuvable(String ressource, Long id) {
        return () -> new RessourceIntrouvableException(ressource + " introuvable : " + id);
    }
}
