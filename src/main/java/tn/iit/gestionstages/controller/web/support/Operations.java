package tn.iit.gestionstages.controller.web.support;

import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.gestionstages.provider.OperationImpossibleException;

/** Exécute une écriture et transforme un refus métier en message lisible par l'utilisateur. */
public final class Operations {

    private Operations() {
    }

    /**
     * Enregistre un formulaire. En cas de refus, le message est ajouté en haut du formulaire
     * et la saisie est conservée.
     *
     * @return {@code true} si l'enregistrement a réussi
     */
    public static boolean enregistrer(BindingResult erreurs, Runnable action) {
        if (erreurs.hasErrors()) {
            return false;
        }
        try {
            action.run();
            return true;
        } catch (OperationImpossibleException e) {
            erreurs.reject("operation.impossible", e.getMessage());
            return false;
        }
    }

    /** Exécute une action simple (suppression, changement de statut) et prépare le message affiché ensuite. */
    public static void executer(RedirectAttributes redirection, String messageSucces, Runnable action) {
        try {
            action.run();
            redirection.addFlashAttribute("succes", messageSucces);
        } catch (OperationImpossibleException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
    }
}
