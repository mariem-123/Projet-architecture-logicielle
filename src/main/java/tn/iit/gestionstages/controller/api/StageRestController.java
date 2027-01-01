package tn.iit.gestionstages.controller.api;

import static tn.iit.gestionstages.controller.web.support.RessourceIntrouvableException.introuvable;

import java.net.URI;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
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

import tn.iit.gestionstages.dto.form.AffectationForm;
import tn.iit.gestionstages.dto.form.AvancementForm;
import tn.iit.gestionstages.dto.form.StageForm;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.view.StageView;
import tn.iit.gestionstages.dto.view.SuiviView;
import tn.iit.gestionstages.service.AffectationService;
import tn.iit.gestionstages.service.StageService;
import tn.iit.gestionstages.service.SuiviService;

@RestController
@RequestMapping("/api/stages")
@Tag(name = "Stages, affectations et suivi")
public class StageRestController {

    private final StageService stages;
    private final AffectationService affectations;
    private final SuiviService suivis;

    public StageRestController(StageService stages, AffectationService affectations, SuiviService suivis) {
        this.stages = stages;
        this.affectations = affectations;
        this.suivis = suivis;
    }

    @GetMapping
    public PageReponse<StageView> lister(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) StatutStage statut,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageReponse.de(stages.rechercher(q, statut), page, taille);
    }

    @GetMapping("/{id}")
    public StageView afficher(@PathVariable Long id) {
        return charger(id);
    }

    @PostMapping
    public ResponseEntity<StageView> creer(@Valid @RequestBody StageForm form) {
        StageView cree = stages.creer(form);
        URI adresse = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(cree.id());
        return ResponseEntity.created(adresse).body(cree);
    }

    @PutMapping("/{id}")
    public StageView modifier(@PathVariable Long id, @Valid @RequestBody StageForm form) {
        charger(id);
        return stages.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        charger(id);
        stages.supprimer(id);
    }

    @Operation(summary = "Affecte ou remplace l'encadrant du stage")
    @PutMapping("/{id}/affectation")
    public StageView affecter(@PathVariable Long id, @Valid @RequestBody AffectationRequete requete) {
        AffectationForm form = new AffectationForm();
        form.setStageId(id);
        form.setEtudiantId(charger(id).etudiantId());
        form.setEnseignantId(requete.enseignantId());
        form.setDateAffectation(requete.dateAffectation());
        affectations.affecter(form);
        return charger(id);
    }

    @DeleteMapping("/{id}/affectation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirerAffectation(@PathVariable Long id) {
        charger(id);
        affectations.retirer(id);
    }

    @Operation(summary = "Étapes et avancements du stage")
    @GetMapping("/{id}/suivi")
    public SuiviView suivi(@PathVariable Long id) {
        return suivis.trouver(id).orElseThrow(introuvable("Stage", id));
    }

    @Operation(summary = "Déclare un avancement (étudiant du stage)")
    @PostMapping("/{id}/avancements")
    @ResponseStatus(HttpStatus.CREATED)
    public SuiviView declarerAvancement(@PathVariable Long id, @Valid @RequestBody AvancementForm form) {
        charger(id);
        suivis.declarerAvancement(id, form);
        return suivi(id);
    }

    @Operation(summary = "Valide l'étape en cours (encadrant du stage)")
    @PostMapping("/{id}/etapes/{etapeId}/validation")
    public SuiviView validerEtape(@PathVariable Long id, @PathVariable Long etapeId) {
        charger(id);
        suivis.validerEtape(id, etapeId);
        return suivi(id);
    }

    private StageView charger(Long id) {
        return stages.trouver(id).orElseThrow(introuvable("Stage", id));
    }
}
