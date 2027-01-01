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
import tn.iit.gestionstages.dto.form.ObservationForm;
import tn.iit.gestionstages.dto.type.StatutRecommandation;
import tn.iit.gestionstages.dto.type.TypeObservation;
import tn.iit.gestionstages.dto.view.ObservationView;
import tn.iit.gestionstages.dto.view.PageView;
import tn.iit.gestionstages.provider.ObservationProvider;

/** Pages des observations et des recommandations. */
@Controller("observationWebController")
@RequestMapping("/observations")
public class ObservationController {

    private final ObservationProvider observations;
    private final ListesDeChoix listes;

    public ObservationController(ObservationProvider observations, ListesDeChoix listes) {
        this.observations = observations;
        this.listes = listes;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "observations";
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String q,
                         @RequestParam(required = false) TypeObservation type,
                         @RequestParam(required = false) StatutRecommandation statut,
                         @RequestParam(defaultValue = "1") int page, Model model) {
        List<ObservationView> resultats = observations.lister().stream()
                .filter(o -> Recherche.contient(q, o.etudiantNom(), o.enseignantNom(), o.description()))
                .filter(o -> Recherche.egal(type, o.type()))
                .filter(o -> Recherche.egal(statut, o.statutRecommandation()))
                .sorted(Comparator.comparing(ObservationView::date).reversed())
                .toList();
        model.addAttribute("page", PageView.de(resultats, page, "/observations",
                Recherche.filtres("q", q, "type", type, "statut", statut)));
        model.addAttribute("types", TypeObservation.values());
        model.addAttribute("statuts", StatutRecommandation.values());
        return "observations/list";
    }

    @GetMapping("/ajouter")
    public String afficherAjout(@ModelAttribute("form") ObservationForm form, Model model) {
        preparerListes(model);
        return "observations/form";
    }

    /** Même formulaire que l'observation, avec le statut de la recommandation en plus. */
    @GetMapping("/recommandations/ajouter")
    public String afficherAjoutRecommandation(@ModelAttribute("form") ObservationForm form, Model model) {
        form.setType(TypeObservation.RECOMMANDATION);
        form.setStatutRecommandation(StatutRecommandation.A_TRAITER);
        preparerListes(model);
        return "observations/form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute("form") ObservationForm form, BindingResult erreurs, Model model,
                          RedirectAttributes redirection) {
        if (!Operations.enregistrer(erreurs, () -> observations.creer(form))) {
            preparerListes(model);
            return "observations/form";
        }
        redirection.addFlashAttribute("succes", form.getType().getLibelle() + " ajoutée avec succès.");
        return "redirect:/observations";
    }

    @GetMapping("/{id:\\d+}/modifier")
    public String afficherModification(@PathVariable Long id, Model model) {
        model.addAttribute("form", ObservationForm.depuis(charger(id)));
        model.addAttribute("idModifie", id);
        preparerListes(model);
        return "observations/form";
    }

    @PostMapping("/{id:\\d+}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") ObservationForm form,
                           BindingResult erreurs, Model model, RedirectAttributes redirection) {
        charger(id);
        if (!Operations.enregistrer(erreurs, () -> observations.modifier(id, form))) {
            model.addAttribute("idModifie", id);
            preparerListes(model);
            return "observations/form";
        }
        redirection.addFlashAttribute("succes", form.getType().getLibelle() + " modifiée avec succès.");
        return "redirect:/observations";
    }

    @PostMapping("/{id:\\d+}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Élément supprimé.", () -> observations.supprimer(id));
        return "redirect:/observations";
    }

    @PostMapping("/{id:\\d+}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam StatutRecommandation statut,
                                RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Statut de la recommandation mis à jour.",
                () -> observations.changerStatut(id, statut));
        return "redirect:/observations";
    }

    private ObservationView charger(Long id) {
        return observations.trouver(id).orElseThrow(introuvable("Observation", id));
    }

    private void preparerListes(Model model) {
        model.addAttribute("etudiants", listes.etudiants());
        model.addAttribute("enseignants", listes.enseignants());
        model.addAttribute("statuts", StatutRecommandation.values());
    }
}
