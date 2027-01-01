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

import tn.iit.gestionstages.dto.form.EtudiantForm;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.view.EtudiantView;
import tn.iit.gestionstages.service.EtudiantService;

@RestController
@RequestMapping("/api/etudiants")
@Tag(name = "Étudiants")
public class EtudiantRestController {

    private final EtudiantService etudiants;

    public EtudiantRestController(EtudiantService etudiants) {
        this.etudiants = etudiants;
    }

    @GetMapping
    public PageReponse<EtudiantView> lister(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String specialite,
            @RequestParam(required = false) String niveau,
            @RequestParam(required = false) StatutStage statut,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int taille) {
        return PageReponse.de(etudiants.rechercher(q, specialite, niveau, statut), page, taille);
    }

    @GetMapping("/{id}")
    public EtudiantView afficher(@PathVariable Long id) {
        return charger(id);
    }

    @PostMapping
    public ResponseEntity<EtudiantView> creer(@Valid @RequestBody EtudiantForm form) {
        EtudiantView cree = etudiants.creer(form);
        URI adresse = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(cree.id());
        return ResponseEntity.created(adresse).body(cree);
    }

    @PutMapping("/{id}")
    public EtudiantView modifier(@PathVariable Long id, @Valid @RequestBody EtudiantForm form) {
        charger(id);
        return etudiants.modifier(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        charger(id);
        etudiants.supprimer(id);
    }

    private EtudiantView charger(Long id) {
        return etudiants.trouver(id).orElseThrow(introuvable("Étudiant", id));
    }
}
