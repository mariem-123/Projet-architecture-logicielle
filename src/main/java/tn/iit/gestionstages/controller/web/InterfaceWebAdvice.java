package tn.iit.gestionstages.controller.web;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

/** Réglages communs aux seuls contrôleurs SSR de ce paquetage (l'API REST n'est pas concernée). */
@ControllerAdvice(basePackageClasses = InterfaceWebAdvice.class)
public class InterfaceWebAdvice {

    /** Retire les espaces inutiles et transforme un champ laissé vide en {@code null}. */
    @InitBinder
    public void nettoyerLesTextes(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }
}
