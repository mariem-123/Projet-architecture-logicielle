package tn.iit.gestionstages.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.security.UtilisateurConnecte;

@RestController
@Tag(name = "Session")
public class MoiRestController {

    @Operation(summary = "Utilisateur connecté", description = "La connexion se fait par POST /connexion "
            + "(champs email et motDePasse) et la déconnexion par POST /deconnexion.")
    @GetMapping("/api/moi")
    public MoiReponse moi(@AuthenticationPrincipal UtilisateurConnecte u) {
        return new MoiReponse(u.getNom(), u.getUsername(), u.getRole(), u.getRole().getLibelle(), u.getEtudiantId(),
                u.getEnseignantId(), u.isMotDePasseProvisoire());
    }
}
