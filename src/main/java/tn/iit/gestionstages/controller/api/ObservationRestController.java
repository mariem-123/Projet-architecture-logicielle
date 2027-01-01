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

import tn.iit.gestionstages.dto.form.ObservationForm;
import tn.iit.gestionstages.dto.type.StatutRecommandation;
import tn.iit.gestionstages.dto.type.TypeObservation;
import tn.iit.gestionstages.dto.view.ObservationView;
import tn.iit.gestionstages.service.ObservationService;

@RestController
@RequestMapping("/api/observations")
@Tag(name = "Observations et recommandations")
public class ObservationRestController {

    private final ObservationService observations;

    public ObservationRestController(ObservationService observations) {
        this.observations = observations;
    }

    @GetMapping
    public PageReponse<ObservationView> lister(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TypeObservation type,
            @RequestParam(required = false) StatutRecommandation statut,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageReponse.de(observations.rechercher(q, type, statut), page, taille);
    }

    @GetMapping("/{id}")
    public ObservationView afficher(@PathVariable Long id) {
        return charger(id);
    }

    @PostMapping
    public ResponseEntity<ObservationView> creer(@Valid @RequestBody ObservationForm form) {
        ObservationView cree = observations.creer(form);
        URI adresse = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(cree.id());
        return ResponseEntity.created(adresse).body(cree);
    }

    @PutMapping("/{id}")
    public ObservationView modifier(@PathVariable Long id, @Valid @RequestBody ObservationForm form) {
        charger(id);
        return observations.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        charger(id);
        observations.supprimer(id);
    }

    @PatchMapping("/{id}/statut")
    public ObservationView changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRecommandationRequete requete) {
        charger(id);
        observations.changerStatut(id, requete.statut());
        return charger(id);
    }

    private ObservationView charger(Long id) {
        return observations.trouver(id).orElseThrow(introuvable("Observation", id));
    }
}
