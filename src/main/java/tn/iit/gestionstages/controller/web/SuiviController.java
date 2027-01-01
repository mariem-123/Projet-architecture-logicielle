package tn.iit.gestionstages.controller.web;

import static tn.iit.gestionstages.controller.web.support.RessourceIntrouvableException.introuvable;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.gestionstages.controller.web.support.Chronologie;
import tn.iit.gestionstages.controller.web.support.Operations;
import tn.iit.gestionstages.controller.web.support.Recherche;
import tn.iit.gestionstages.dto.form.AvancementForm;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.view.PageView;
import tn.iit.gestionstages.dto.view.StageView;
import tn.iit.gestionstages.provider.ObservationProvider;
import tn.iit.gestionstages.provider.StageProvider;
import tn.iit.gestionstages.provider.SuiviProvider;

/** Pages de suivi de l'avancement des stages. */
@Controller("suiviWebController")
@RequestMapping("/stages")
public class SuiviController {

    private final SuiviProvider suivis;
    private final StageProvider stages;
    private final ObservationProvider observations;
    private final Chronologie chronologie;

    public SuiviController(SuiviProvider suivis,
            StageProvider stages,
            ObservationProvider observations,
            Chronologie chronologie) {
        this.suivis = suivis;
        this.stages = stages;
        this.observations = observations;
        this.chronologie = chronologie;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "suivi";
    }

    /** Vue d'ensemble : l'avancement de tous les stages. */
    @GetMapping("/suivi")
    public String lister(@RequestParam(required = false) String q,
                         @RequestParam(required = false) StatutStage statut,
                         @RequestParam(defaultValue = "1") int page, Model model) {
        List<StageView> resultats = stages.lister().stream()
                .filter(s -> Recherche.contient(q, s.titre(), s.etudiantNom(), s.enseignantNom()))
                .filter(s -> Recherche.egal(statut, s.statut()))
                .toList();
        model.addAttribute("page", PageView.de(resultats, page, "/stages/suivi",
                Recherche.filtres("q", q, "statut", statut)));
        model.addAttribute("statuts", StatutStage.values());
        return "stages/suivi-list";
    }

    /** Suivi détaillé d'un stage. */
    @GetMapping("/{id:\\d+}/suivi")
    public String afficher(@PathVariable Long id, Model model) {
        AvancementForm form = new AvancementForm();
        form.setProgression(charger(id).progression());
        model.addAttribute("form", form);
        return afficherSuivi(id, model);
    }

    @PostMapping("/{id:\\d+}/suivi")
    public String declarerAvancement(@PathVariable Long id, @Valid @ModelAttribute("form") AvancementForm form,
                                     BindingResult erreurs, Model model, RedirectAttributes redirection) {
        charger(id);
        if (!Operations.enregistrer(erreurs, () -> suivis.declarerAvancement(id, form))) {
            return afficherSuivi(id, model);
        }
        redirection.addFlashAttribute("succes", "Avancement enregistré : " + form.getProgression() + " %.");
        return "redirect:/stages/" + id + "/suivi";
    }

    @PostMapping("/{id:\\d+}/suivi/etapes/{etapeId:\\d+}/valider")
    public String validerEtape(@PathVariable Long id, @PathVariable Long etapeId, RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Étape validée.", () -> suivis.validerEtape(id, etapeId));
        return "redirect:/stages/" + id + "/suivi";
    }

    private String afficherSuivi(Long id, Model model) {
        StageView stage = charger(id);
        model.addAttribute("stage", stage);
        model.addAttribute("suivi", suivis.trouver(id).orElseThrow(introuvable("Suivi du stage", id)));
        model.addAttribute("chronologie", chronologie.pour(List.of(stage)));
        model.addAttribute("observations", observations.lister().stream()
                .filter(o -> o.etudiantId().equals(stage.etudiantId())).toList());
        return "stages/suivi";
    }

    private StageView charger(Long id) {
        return stages.trouver(id).orElseThrow(introuvable("Stage", id));
    }
}
