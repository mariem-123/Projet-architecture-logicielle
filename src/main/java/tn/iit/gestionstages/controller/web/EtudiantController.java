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
import tn.iit.gestionstages.dto.form.EtudiantForm;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.view.EtudiantView;
import tn.iit.gestionstages.dto.view.PageView;
import tn.iit.gestionstages.provider.EtudiantProvider;
import tn.iit.gestionstages.provider.ObservationProvider;
import tn.iit.gestionstages.provider.StageProvider;

/** Pages de gestion des étudiants. */
@Controller("etudiantWebController")
@RequestMapping("/etudiants")
public class EtudiantController {

    private final EtudiantProvider etudiants;
    private final StageProvider stages;
    private final ObservationProvider observations;

    public EtudiantController(EtudiantProvider etudiants,
            StageProvider stages,
            ObservationProvider observations) {
        this.etudiants = etudiants;
        this.stages = stages;
        this.observations = observations;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "etudiants";
    }

    @GetMapping
    public String lister(@RequestParam(required = false) String q,
                         @RequestParam(required = false) String specialite,
                         @RequestParam(required = false) String niveau,
                         @RequestParam(required = false) StatutStage statut,
                         @RequestParam(defaultValue = "1") int page, Model model) {
        List<EtudiantView> resultats = etudiants.lister().stream()
                .filter(e -> Recherche.contient(q, e.nomComplet(), e.email(), e.numeroEtudiant()))
                .filter(e -> Recherche.egal(specialite, e.specialite()))
                .filter(e -> Recherche.egal(niveau, e.niveau()))
                .filter(e -> Recherche.egal(statut, e.statutStage()))
                .toList();
        model.addAttribute("page", PageView.de(resultats, page, "/etudiants",
                Recherche.filtres("q", q, "specialite", specialite, "niveau", niveau, "statut", statut)));
        preparerListes(model);
        model.addAttribute("statuts", StatutStage.values());
        return "etudiants/list";
    }

    @GetMapping("/{id:\\d+}")
    public String afficher(@PathVariable Long id, Model model) {
        model.addAttribute("etudiant", charger(id));
        model.addAttribute("stages", stages.lister().stream().filter(s -> s.etudiantId().equals(id)).toList());
        model.addAttribute("observations",
                observations.lister().stream().filter(o -> o.etudiantId().equals(id)).toList());
        return "etudiants/details";
    }

    @GetMapping("/ajouter")
    public String afficherAjout(@ModelAttribute("form") EtudiantForm form, Model model) {
        preparerListes(model);
        return "etudiants/form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute("form") EtudiantForm form, BindingResult erreurs, Model model,
                          RedirectAttributes redirection) {
        if (!Operations.enregistrer(erreurs, () -> etudiants.creer(form))) {
            preparerListes(model);
            return "etudiants/form";
        }
        redirection.addFlashAttribute("succes", "Étudiant ajouté avec succès.");
        return "redirect:/etudiants";
    }

    @GetMapping("/{id:\\d+}/modifier")
    public String afficherModification(@PathVariable Long id, Model model) {
        model.addAttribute("form", EtudiantForm.depuis(charger(id)));
        model.addAttribute("idModifie", id);
        preparerListes(model);
        return "etudiants/form";
    }

    @PostMapping("/{id:\\d+}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") EtudiantForm form,
                           BindingResult erreurs, Model model, RedirectAttributes redirection) {
        charger(id);
        if (!Operations.enregistrer(erreurs, () -> etudiants.modifier(id, form))) {
            model.addAttribute("idModifie", id);
            preparerListes(model);
            return "etudiants/form";
        }
        redirection.addFlashAttribute("succes", "Étudiant modifié avec succès.");
        return "redirect:/etudiants/" + id;
    }

    @PostMapping("/{id:\\d+}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        charger(id);
        Operations.executer(redirection, "Étudiant supprimé.", () -> etudiants.supprimer(id));
        return "redirect:/etudiants";
    }

    private EtudiantView charger(Long id) {
        return etudiants.trouver(id).orElseThrow(introuvable("Étudiant", id));
    }

    private void preparerListes(Model model) {
        model.addAttribute("specialites", ListesDeChoix.SPECIALITES);
        model.addAttribute("niveaux", ListesDeChoix.NIVEAUX);
    }
}
