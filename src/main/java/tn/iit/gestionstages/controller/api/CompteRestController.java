package tn.iit.gestionstages.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.dto.form.ActivationCompteForm;
import tn.iit.gestionstages.dto.view.CompteGestionView;
import tn.iit.gestionstages.dto.view.MotDePasseProvisoireView;
import tn.iit.gestionstages.entity.Role;
import tn.iit.gestionstages.service.CompteService;

@RestController
@RequestMapping("/api/comptes")
@Tag(name = "Comptes")
public class CompteRestController {

    private final CompteService comptes;

    public CompteRestController(CompteService comptes) {
        this.comptes = comptes;
    }

    @Operation(summary = "Rechercher les comptes et les personnes pouvant recevoir un compte")
    @GetMapping
    public PageReponse<CompteGestionView> lister(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageReponse.de(comptes.rechercherPourGestion(q), page, taille);
    }

    @Operation(summary = "Créer ou réinitialiser le compte d'un étudiant")
    @PostMapping("/etudiants/{id:\\d+}/mot-de-passe")
    public ResponseEntity<MotDePasseProvisoireView> motDePasseEtudiant(@PathVariable Long id) {
        return motDePasse(Role.ETUDIANT, id);
    }

    @Operation(summary = "Créer ou réinitialiser le compte d'un enseignant")
    @PostMapping("/enseignants/{id:\\d+}/mot-de-passe")
    public ResponseEntity<MotDePasseProvisoireView> motDePasseEnseignant(@PathVariable Long id) {
        return motDePasse(Role.ENSEIGNANT, id);
    }

    @Operation(summary = "Activer ou désactiver le compte d'un étudiant")
    @PatchMapping("/etudiants/{id:\\d+}/activation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activationEtudiant(@PathVariable Long id, @Valid @RequestBody ActivationCompteForm form) {
        comptes.changerActivation(Role.ETUDIANT, id, form.actif());
    }

    @Operation(summary = "Activer ou désactiver le compte d'un enseignant")
    @PatchMapping("/enseignants/{id:\\d+}/activation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activationEnseignant(@PathVariable Long id, @Valid @RequestBody ActivationCompteForm form) {
        comptes.changerActivation(Role.ENSEIGNANT, id, form.actif());
    }

    private ResponseEntity<MotDePasseProvisoireView> motDePasse(Role role, Long id) {
        String provisoire = comptes.creerOuReinitialiser(role, id);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new MotDePasseProvisoireView(provisoire));
    }
}
