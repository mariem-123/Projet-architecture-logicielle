package tn.iit.gestionstages.controller.web;

import static tn.iit.gestionstages.controller.web.support.RessourceIntrouvableException.introuvable;

import java.util.Comparator;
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
import tn.iit.gestionstages.dto.form.ReunionForm;
import tn.iit.gestionstages.dto.type.StatutReunion;
import tn.iit.gestionstages.dto.view.PageView;
import tn.iit.gestionstages.dto.view.ReunionView;
import tn.iit.gestionstages.provider.ReunionProvider;

/** Pages de gestion des réunions de suivi. */
@Controller("reunionWebController")
@RequestMapping("/reunions")
public class ReunionController {

    private final ReunionProvider reunions;
    private final ListesDeChoix listes;

    public ReunionController(ReunionProvider reunions, ListesDeChoix listes) {
        this.reunions = reunions;
        this.listes = listes;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "reunions";
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String q,
                         @RequestParam(required = false) StatutReunion statut,
                         @RequestParam(defaultValue = "1") int page, Model model) {
        List<ReunionView> resultats = reunions.lister().stream()
                .filter(r -> Recherche.contient(q, r.sujet(), r.etudiantNom(), r.enseignantNom(), r.lieu()))
                .filter(r -> Recherche.egal(statut, r.statut()))
                .sorted(Comparator.comparing(ReunionView::dateHeure).reversed())
                .toList();
        model.addAttribute("page", PageView.de(resultats, page, "/reunions",
                Recherche.filtres("q", q, "statut", statut)));
        model.addAttribute("statuts", StatutReunion.values());
        return "reunions/list";
    }

    @GetMapping("/{id:\\d+}")
    public String afficher(@PathVariable Long id, Model model) {
        model.addAttribute("reunion", charger(id));
        return "reunions/details";
    }

    @GetMapping("/ajouter")
    public String afficherAjout(@ModelAttribute("form") ReunionForm form, Model model) {
        preparerListes(model);
        return "reunions/form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute("form") ReunionForm form, BindingResult erreurs, Model model,
                          RedirectAttributes redirection) {
        if (!Operations.enregistrer(erreurs, () -> reunions.creer(form))) {
            preparerListes(model);
            return "reunions/form";
        }
        redirection.addFlashAttribute("succes", "Réunion planifiée avec succès.");
        return "redirect:/reunions";
    }

    @GetMapping("/{id:\\d+}/modifier")
    public String afficherModification(@PathVariable Long id, Model model) {
        model.addAttribute("form", ReunionForm.depuis(charger(id)));
        model.addAttribute("idModifie", id);
        preparerListes(model);
        return "reunions/form";
    }

    @PostMapping("/{id:\\d+}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") ReunionForm form,
                           BindingResult erreurs, Model model, RedirectAttributes redirection) {
        charger(id);
        if (!Operations.enregistrer(erreurs, () -> reunions.modifier(id, form))) {
            model.addAttribute("idModifie", id);
            preparerListes(model);
            return "reunions/form";
        }
        redirection.addFlashAttribute("succes", "Réunion modifiée avec succès.");
        return "redirect:/reunions/" + id;
    }

    @PostMapping("/{id:\\d+}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Réunion supprimée.", () -> reunions.supprimer(id));
        return "redirect:/reunions";
    }

    private ReunionView charger(Long id) {
        return reunions.trouver(id).orElseThrow(introuvable("Réunion", id));
    }

    private void preparerListes(Model model) {
        model.addAttribute("stages", listes.stages());
        model.addAttribute("statuts", StatutReunion.values());
    }
}
