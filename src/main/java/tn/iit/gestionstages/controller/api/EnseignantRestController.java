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

import tn.iit.gestionstages.dto.form.EnseignantForm;
import tn.iit.gestionstages.dto.view.EnseignantView;
import tn.iit.gestionstages.service.EnseignantService;

@RestController
@RequestMapping("/api/enseignants")
@Tag(name = "Enseignants")
public class EnseignantRestController {

    private final EnseignantService enseignants;

    public EnseignantRestController(EnseignantService enseignants) {
        this.enseignants = enseignants;
    }

    @GetMapping
    public PageReponse<EnseignantView> lister(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String departement,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageReponse.de(enseignants.rechercher(q, departement), page, taille);
    }

    @GetMapping("/{id}")
    public EnseignantView afficher(@PathVariable Long id) {
        return charger(id);
    }

    @PostMapping
    public ResponseEntity<EnseignantView> creer(@Valid @RequestBody EnseignantForm form) {
        EnseignantView cree = enseignants.creer(form);
        URI adresse = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(cree.id());
        return ResponseEntity.created(adresse).body(cree);
    }

    @PutMapping("/{id}")
    public EnseignantView modifier(@PathVariable Long id, @Valid @RequestBody EnseignantForm form) {
        charger(id);
        return enseignants.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        charger(id);
        enseignants.supprimer(id);
    }

    private EnseignantView charger(Long id) {
        return enseignants.trouver(id).orElseThrow(introuvable("Enseignant", id));
    }
}
