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
import tn.iit.gestionstages.dto.form.LivrableForm;
import tn.iit.gestionstages.dto.type.StatutLivrable;
import tn.iit.gestionstages.dto.view.LivrableView;
import tn.iit.gestionstages.dto.view.PageView;
import tn.iit.gestionstages.provider.LivrableProvider;

/** Pages de gestion des livrables de stage. */
@Controller("livrableWebController")
@RequestMapping("/livrables")
public class LivrableController {

    private final LivrableProvider livrables;
    private final ListesDeChoix listes;

    public LivrableController(LivrableProvider livrables, ListesDeChoix listes) {
        this.livrables = livrables;
        this.listes = listes;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "livrables";
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String q,
                         @RequestParam(required = false) StatutLivrable statut,
                         @RequestParam(defaultValue = "1") int page, Model model) {
        List<LivrableView> resultats = livrables.lister().stream()
                .filter(l -> Recherche.contient(q, l.titre(), l.etudiantNom(), l.stageTitre(), l.nomFichier()))
                .filter(l -> Recherche.egal(statut, l.statut()))
                .sorted(Comparator.comparing(LivrableView::dateSoumission).reversed())
                .toList();
        model.addAttribute("page", PageView.de(resultats, page, "/livrables",
                Recherche.filtres("q", q, "statut", statut)));
        model.addAttribute("statuts", StatutLivrable.values());
        return "livrables/list";
    }

    @GetMapping("/ajouter")
    public String afficherAjout(@ModelAttribute("form") LivrableForm form, Model model) {
        preparerListes(model);
        return "livrables/form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute("form") LivrableForm form, BindingResult erreurs, Model model,
                          RedirectAttributes redirection) {
        if (!Operations.enregistrer(erreurs, () -> livrables.creer(form))) {
            preparerListes(model);
            return "livrables/form";
        }
        redirection.addFlashAttribute("succes", "Livrable ajouté avec succès.");
        return "redirect:/livrables";
    }

    @GetMapping("/{id:\\d+}/modifier")
    public String afficherModification(@PathVariable Long id, Model model) {
        model.addAttribute("form", LivrableForm.depuis(charger(id)));
        model.addAttribute("idModifie", id);
        preparerListes(model);
        return "livrables/form";
    }

    @PostMapping("/{id:\\d+}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") LivrableForm form,
                           BindingResult erreurs, Model model, RedirectAttributes redirection) {
        charger(id);
        if (!Operations.enregistrer(erreurs, () -> livrables.modifier(id, form))) {
            model.addAttribute("idModifie", id);
            preparerListes(model);
            return "livrables/form";
        }
        redirection.addFlashAttribute("succes", "Livrable modifié avec succès.");
        return "redirect:/livrables";
    }

    @PostMapping("/{id:\\d+}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Livrable supprimé.", () -> livrables.supprimer(id));
        return "redirect:/livrables";
    }

    @PostMapping("/{id:\\d+}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam StatutLivrable statut,
                                RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Statut du livrable mis à jour.", () -> livrables.changerStatut(id, statut));
        return "redirect:/livrables";
    }

    private LivrableView charger(Long id) {
        return livrables.trouver(id).orElseThrow(introuvable("Livrable", id));
    }

    private void preparerListes(Model model) {
        model.addAttribute("stages", listes.stages());
        model.addAttribute("statuts", StatutLivrable.values());
    }
}
