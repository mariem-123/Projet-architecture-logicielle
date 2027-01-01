package tn.iit.gestionstages.controller.api;

import static tn.iit.gestionstages.controller.web.support.RessourceIntrouvableException.introuvable;

import java.net.URI;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import tn.iit.gestionstages.dto.form.EntrepriseForm;
import tn.iit.gestionstages.dto.view.EntrepriseView;
import tn.iit.gestionstages.service.EntrepriseService;

@RestController
@RequestMapping("/api/entreprises")
@Tag(name = "Entreprises")
public class EntrepriseRestController {

    private final EntrepriseService entreprises;

    public EntrepriseRestController(EntrepriseService entreprises) {
        this.entreprises = entreprises;
    }

    @GetMapping
    public PageReponse<EntrepriseView> lister(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String ville,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageReponse.de(entreprises.rechercher(q, ville), page, taille);
    }

    @GetMapping("/{id}")
    public EntrepriseView afficher(@PathVariable Long id) {
        return charger(id);
    }

    @PostMapping
    public ResponseEntity<EntrepriseView> creer(@Valid @RequestBody EntrepriseForm form) {
        EntrepriseView cree = entreprises.creer(form);
        URI adresse = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(cree.id());
        return ResponseEntity.created(adresse).body(cree);
    }

    @PutMapping("/{id}")
    public EntrepriseView modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseForm form) {
        charger(id);
        return entreprises.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        charger(id);
        entreprises.supprimer(id);
    }

    private EntrepriseView charger(Long id) {
        return entreprises.trouver(id).orElseThrow(introuvable("Entreprise", id));
    }
}
