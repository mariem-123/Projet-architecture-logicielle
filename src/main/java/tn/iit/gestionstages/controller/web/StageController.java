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

import tn.iit.gestionstages.controller.web.support.ListesDeChoix;
import tn.iit.gestionstages.controller.web.support.Operations;
import tn.iit.gestionstages.controller.web.support.Recherche;
import tn.iit.gestionstages.dto.form.StageForm;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.view.PageView;
import tn.iit.gestionstages.dto.view.StageView;
import tn.iit.gestionstages.provider.LivrableProvider;
import tn.iit.gestionstages.provider.ReunionProvider;
import tn.iit.gestionstages.provider.StageProvider;

/** Pages de gestion des stages. */
@Controller("stageWebController")
@RequestMapping("/stages")
public class StageController {

    private final StageProvider stages;
    private final ReunionProvider reunions;
    private final LivrableProvider livrables;
    private final ListesDeChoix listes;

    public StageController(StageProvider stages,
            ReunionProvider reunions,
            LivrableProvider livrables,
            ListesDeChoix listes) {
        this.stages = stages;
        this.reunions = reunions;
        this.livrables = livrables;
        this.listes = listes;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "stages";
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String q,
                         @RequestParam(required = false) StatutStage statut,
                         @RequestParam(defaultValue = "1") int page, Model model) {
        List<StageView> resultats = stages.lister().stream()
                .filter(s -> Recherche.contient(q, s.titre(), s.etudiantNom(), s.entrepriseNom(), s.enseignantNom()))
                .filter(s -> Recherche.egal(statut, s.statut()))
                .toList();
        model.addAttribute("page", PageView.de(resultats, page, "/stages",
                Recherche.filtres("q", q, "statut", statut)));
        model.addAttribute("statuts", StatutStage.values());
        return "stages/list";
    }

    @GetMapping("/{id:\\d+}")
    public String afficher(@PathVariable Long id, Model model) {
        model.addAttribute("stage", charger(id));
        model.addAttribute("reunions", reunions.lister().stream().filter(r -> r.stageId().equals(id)).toList());
        model.addAttribute("livrables", livrables.lister().stream().filter(l -> l.stageId().equals(id)).toList());
        return "stages/details";
    }

    @GetMapping("/ajouter")
    public String afficherAjout(@ModelAttribute("form") StageForm form, Model model) {
        preparerListes(model);
        return "stages/form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute("form") StageForm form, BindingResult erreurs, Model model,
                          RedirectAttributes redirection) {
        if (!Operations.enregistrer(erreurs, () -> stages.creer(form))) {
            preparerListes(model);
            return "stages/form";
        }
        redirection.addFlashAttribute("succes", "Stage ajouté avec succès.");
        return "redirect:/stages";
    }

    @GetMapping("/{id:\\d+}/modifier")
    public String afficherModification(@PathVariable Long id, Model model) {
        model.addAttribute("form", StageForm.depuis(charger(id)));
        model.addAttribute("idModifie", id);
        preparerListes(model);
        return "stages/form";
    }

    @PostMapping("/{id:\\d+}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") StageForm form,
                           BindingResult erreurs, Model model, RedirectAttributes redirection) {
        charger(id);
        if (!Operations.enregistrer(erreurs, () -> stages.modifier(id, form))) {
            model.addAttribute("idModifie", id);
            preparerListes(model);
            return "stages/form";
        }
        redirection.addFlashAttribute("succes", "Stage modifié avec succès.");
        return "redirect:/stages/" + id;
    }

    @PostMapping("/{id:\\d+}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Stage supprimé.", () -> stages.supprimer(id));
        return "redirect:/stages";
    }

    private StageView charger(Long id) {
        return stages.trouver(id).orElseThrow(introuvable("Stage", id));
    }

    private void preparerListes(Model model) {
        model.addAttribute("etudiants", listes.etudiants());
        model.addAttribute("entreprises", listes.entreprises());
        model.addAttribute("enseignants", listes.enseignants());
        model.addAttribute("statuts", StatutStage.values());
    }
}
