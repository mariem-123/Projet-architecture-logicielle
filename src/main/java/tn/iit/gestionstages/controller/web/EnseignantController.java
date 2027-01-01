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
import tn.iit.gestionstages.dto.form.EnseignantForm;
import tn.iit.gestionstages.dto.view.EnseignantView;
import tn.iit.gestionstages.dto.view.PageView;
import tn.iit.gestionstages.provider.EnseignantProvider;
import tn.iit.gestionstages.provider.StageProvider;

/** Pages de gestion des enseignants encadrants. */
@Controller("enseignantWebController")
@RequestMapping("/enseignants")
public class EnseignantController {

    private final EnseignantProvider enseignants;
    private final StageProvider stages;

    public EnseignantController(EnseignantProvider enseignants, StageProvider stages) {
        this.enseignants = enseignants;
        this.stages = stages;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "enseignants";
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String q,
                         @RequestParam(required = false) String departement,
                         @RequestParam(defaultValue = "1") int page, Model model) {
        List<EnseignantView> resultats = enseignants.lister().stream()
                .filter(e -> Recherche.contient(q, e.nomComplet(), e.email(), e.specialite()))
                .filter(e -> Recherche.egal(departement, e.departement()))
                .toList();
        model.addAttribute("page", PageView.de(resultats, page, "/enseignants",
                Recherche.filtres("q", q, "departement", departement)));
        preparerListes(model);
        return "enseignants/list";
    }

    @GetMapping("/{id:\\d+}")
    public String afficher(@PathVariable Long id, Model model) {
        model.addAttribute("enseignant", charger(id));
        model.addAttribute("stages", stages.lister().stream().filter(s -> id.equals(s.enseignantId())).toList());
        return "enseignants/details";
    }

    @GetMapping("/ajouter")
    public String afficherAjout(@ModelAttribute("form") EnseignantForm form, Model model) {
        preparerListes(model);
        return "enseignants/form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute("form") EnseignantForm form, BindingResult erreurs, Model model,
                          RedirectAttributes redirection) {
        if (!Operations.enregistrer(erreurs, () -> enseignants.creer(form))) {
            preparerListes(model);
            return "enseignants/form";
        }
        redirection.addFlashAttribute("succes", "Enseignant ajouté avec succès.");
        return "redirect:/enseignants";
    }

    @GetMapping("/{id:\\d+}/modifier")
    public String afficherModification(@PathVariable Long id, Model model) {
        model.addAttribute("form", EnseignantForm.depuis(charger(id)));
        model.addAttribute("idModifie", id);
        preparerListes(model);
        return "enseignants/form";
    }

    @PostMapping("/{id:\\d+}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") EnseignantForm form,
                           BindingResult erreurs, Model model, RedirectAttributes redirection) {
        charger(id);
        if (!Operations.enregistrer(erreurs, () -> enseignants.modifier(id, form))) {
            model.addAttribute("idModifie", id);
            preparerListes(model);
            return "enseignants/form";
        }
        redirection.addFlashAttribute("succes", "Enseignant modifié avec succès.");
        return "redirect:/enseignants/" + id;
    }

    @PostMapping("/{id:\\d+}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Enseignant supprimé.", () -> enseignants.supprimer(id));
        return "redirect:/enseignants";
    }

    private EnseignantView charger(Long id) {
        return enseignants.trouver(id).orElseThrow(introuvable("Enseignant", id));
    }

    private void preparerListes(Model model) {
        model.addAttribute("departements", ListesDeChoix.DEPARTEMENTS);
    }
}
