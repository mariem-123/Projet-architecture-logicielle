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

import tn.iit.gestionstages.controller.web.support.Operations;
import tn.iit.gestionstages.controller.web.support.Recherche;
import tn.iit.gestionstages.dto.form.EntrepriseForm;
import tn.iit.gestionstages.dto.view.EntrepriseView;
import tn.iit.gestionstages.dto.view.PageView;
import tn.iit.gestionstages.provider.EntrepriseProvider;
import tn.iit.gestionstages.provider.StageProvider;

/** Pages de gestion des entreprises d'accueil. */
@Controller("entrepriseWebController")
@RequestMapping("/entreprises")
public class EntrepriseController {

    private final EntrepriseProvider entreprises;
    private final StageProvider stages;

    public EntrepriseController(EntrepriseProvider entreprises, StageProvider stages) {
        this.entreprises = entreprises;
        this.stages = stages;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "entreprises";
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String q,
                         @RequestParam(required = false) String ville,
                         @RequestParam(defaultValue = "1") int page, Model model) {
        List<EntrepriseView> toutes = entreprises.lister();
        List<EntrepriseView> resultats = toutes.stream()
                .filter(e -> Recherche.contient(q, e.nom(), e.secteur(), e.responsable()))
                .filter(e -> Recherche.egal(ville, e.ville()))
                .toList();
        model.addAttribute("page", PageView.de(resultats, page, "/entreprises",
                Recherche.filtres("q", q, "ville", ville)));
        model.addAttribute("villes", toutes.stream().map(EntrepriseView::ville).distinct().sorted().toList());
        return "entreprises/list";
    }

    @GetMapping("/{id:\\d+}")
    public String afficher(@PathVariable Long id, Model model) {
        model.addAttribute("entreprise", charger(id));
        model.addAttribute("stages", stages.lister().stream().filter(s -> s.entrepriseId().equals(id)).toList());
        return "entreprises/details";
    }

    @GetMapping("/ajouter")
    public String afficherAjout(@ModelAttribute("form") EntrepriseForm form) {
        return "entreprises/form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute("form") EntrepriseForm form, BindingResult erreurs,
                          RedirectAttributes redirection) {
        if (!Operations.enregistrer(erreurs, () -> entreprises.creer(form))) {
            return "entreprises/form";
        }
        redirection.addFlashAttribute("succes", "Entreprise ajoutée avec succès.");
        return "redirect:/entreprises";
    }

    @GetMapping("/{id:\\d+}/modifier")
    public String afficherModification(@PathVariable Long id, Model model) {
        model.addAttribute("form", EntrepriseForm.depuis(charger(id)));
        model.addAttribute("idModifie", id);
        return "entreprises/form";
    }

    @PostMapping("/{id:\\d+}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") EntrepriseForm form,
                           BindingResult erreurs, Model model, RedirectAttributes redirection) {
        charger(id);
        if (!Operations.enregistrer(erreurs, () -> entreprises.modifier(id, form))) {
            model.addAttribute("idModifie", id);
            return "entreprises/form";
        }
        redirection.addFlashAttribute("succes", "Entreprise modifiée avec succès.");
        return "redirect:/entreprises/" + id;
    }

    @PostMapping("/{id:\\d+}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Entreprise supprimée.", () -> entreprises.supprimer(id));
        return "redirect:/entreprises";
    }

    private EntrepriseView charger(Long id) {
        return entreprises.trouver(id).orElseThrow(introuvable("Entreprise", id));
    }
}
