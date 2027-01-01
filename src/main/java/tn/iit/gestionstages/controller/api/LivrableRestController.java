package tn.iit.gestionstages.controller.api;

import static tn.iit.gestionstages.controller.web.support.RessourceIntrouvableException.introuvable;

import java.net.URI;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import tn.iit.gestionstages.dto.form.LivrableForm;
import tn.iit.gestionstages.dto.type.StatutLivrable;
import tn.iit.gestionstages.dto.view.LivrableView;
import tn.iit.gestionstages.service.LivrableService;

@RestController
@RequestMapping("/api/livrables")
@Tag(name = "Livrables")
public class LivrableRestController {

    private final LivrableService livrables;

    public LivrableRestController(LivrableService livrables) {
        this.livrables = livrables;
    }

    @GetMapping
    public PageReponse<LivrableView> lister(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) StatutLivrable statut,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageReponse.de(livrables.rechercher(q, statut), page, taille);
    }

    @GetMapping("/{id}")
    public LivrableView afficher(@PathVariable Long id) {
        return charger(id);
    }

    @PostMapping
    public ResponseEntity<LivrableView> creer(@Valid @RequestBody LivrableForm form) {
        LivrableView cree = livrables.creer(form);
        URI adresse = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(cree.id());
        return ResponseEntity.created(adresse).body(cree);
    }

    @PutMapping("/{id}")
    public LivrableView modifier(@PathVariable Long id, @Valid @RequestBody LivrableForm form) {
        charger(id);
        return livrables.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        charger(id);
        livrables.supprimer(id);
    }

    @PatchMapping("/{id}/statut")
    public LivrableView changerStatut(@PathVariable Long id, @Valid @RequestBody StatutLivrableRequete requete) {
        charger(id);
        livrables.changerStatut(id, requete.statut());
        return charger(id);
    }

    private LivrableView charger(Long id) {
        return livrables.trouver(id).orElseThrow(introuvable("Livrable", id));
    }
}
