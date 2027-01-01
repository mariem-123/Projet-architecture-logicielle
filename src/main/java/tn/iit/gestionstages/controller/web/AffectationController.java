package tn.iit.gestionstages.controller.web;

import static tn.iit.gestionstages.controller.web.support.RessourceIntrouvableException.introuvable;

import java.time.LocalDate;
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
import tn.iit.gestionstages.dto.form.AffectationForm;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.view.PageView;
import tn.iit.gestionstages.dto.view.StageView;
import tn.iit.gestionstages.provider.AffectationProvider;
import tn.iit.gestionstages.provider.StageProvider;

/** Pages d'affectation des enseignants encadrants. */
@Controller("affectationWebController")
@RequestMapping("/affectations")
public class AffectationController {

    private final AffectationProvider affectations;
    private final StageProvider stages;
    private final ListesDeChoix listes;

    public AffectationController(AffectationProvider affectations, StageProvider stages, ListesDeChoix listes) {
        this.affectations = affectations;
        this.stages = stages;
        this.listes = listes;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "affectations";
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String q,
                         @RequestParam(defaultValue = "1") int page, Model model) {
        List<StageView> tous = stages.lister();
        List<StageView> affectes = tous.stream()
                .filter(s -> s.enseignantId() != null)
                .filter(s -> Recherche.contient(q, s.etudiantNom(), s.enseignantNom(), s.titre()))
                .toList();
        model.addAttribute("page", PageView.de(affectes, page, "/affectations", Recherche.filtres("q", q)));
        model.addAttribute("sansEncadrant", tous.stream()
                .filter(s -> s.enseignantId() == null && s.statut() != StatutStage.ANNULE).toList());
        return "affectations/list";
    }

    /** Depuis la liste, l'étudiant et le stage peuvent être présélectionnés dans l'adresse. */
    @GetMapping("/ajouter")
    public String afficherAjout(@ModelAttribute("form") AffectationForm form, Model model) {
        if (form.getDateAffectation() == null) {
            form.setDateAffectation(LocalDate.now());
        }
        preparerListes(model);
        return "affectations/form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute("form") AffectationForm form, BindingResult erreurs, Model model,
                          RedirectAttributes redirection) {
        if (!Operations.enregistrer(erreurs, () -> affectations.affecter(form))) {
            preparerListes(model);
            return "affectations/form";
        }
        StageView stage = charger(form.getStageId());
        redirection.addFlashAttribute("succes",
                "Affectation confirmée : " + stage.enseignantNom() + " encadre " + stage.etudiantNom() + ".");
        return "redirect:/affectations";
    }

    @PostMapping("/{id:\\d+}/supprimer")
    public String retirer(@PathVariable Long id, RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Affectation retirée.", () -> affectations.retirer(id));
        return "redirect:/affectations";
    }

    private StageView charger(Long id) {
        return stages.trouver(id).orElseThrow(introuvable("Stage", id));
    }

    private void preparerListes(Model model) {
        model.addAttribute("etudiants", listes.etudiants());
        model.addAttribute("enseignants", listes.enseignants());
        model.addAttribute("stages", listes.stages());
    }
}
