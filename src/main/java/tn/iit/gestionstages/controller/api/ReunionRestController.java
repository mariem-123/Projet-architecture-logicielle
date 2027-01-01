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

import tn.iit.gestionstages.dto.form.ReunionForm;
import tn.iit.gestionstages.dto.type.StatutReunion;
import tn.iit.gestionstages.dto.view.ReunionView;
import tn.iit.gestionstages.service.ReunionService;

@RestController
@RequestMapping("/api/reunions")
@Tag(name = "Réunions")
public class ReunionRestController {

    private final ReunionService reunions;

    public ReunionRestController(ReunionService reunions) {
        this.reunions = reunions;
    }

    @GetMapping
    public PageReponse<ReunionView> lister(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) StatutReunion statut,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageReponse.de(reunions.rechercher(q, statut), page, taille);
    }

    @GetMapping("/{id}")
    public ReunionView afficher(@PathVariable Long id) {
        return charger(id);
    }

    @PostMapping
    public ResponseEntity<ReunionView> creer(@Valid @RequestBody ReunionForm form) {
        ReunionView cree = reunions.creer(form);
        URI adresse = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(cree.id());
        return ResponseEntity.created(adresse).body(cree);
    }

    @PutMapping("/{id}")
    public ReunionView modifier(@PathVariable Long id, @Valid @RequestBody ReunionForm form) {
        charger(id);
        return reunions.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        charger(id);
        reunions.supprimer(id);
    }

    private ReunionView charger(Long id) {
        return reunions.trouver(id).orElseThrow(introuvable("Réunion", id));
    }
}
