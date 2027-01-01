package tn.iit.gestionstages.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * TEMPORAIRE : déconnexion visuelle seulement. L'application ne gère pas encore de comptes ;
 * cette classe pourra être remplacée par Spring Security.
 */
@Controller
public class DeconnexionController {

    @PostMapping("/deconnexion")
    public String deconnecter() {
        return "redirect:/deconnexion";
    }

    @GetMapping("/deconnexion")
    public String confirmer() {
        return "deconnexion";
    }
}
