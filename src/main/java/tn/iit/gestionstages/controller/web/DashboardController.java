package tn.iit.gestionstages.controller.web;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import tn.iit.gestionstages.controller.web.support.Chronologie;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.view.RepartitionView;
import tn.iit.gestionstages.dto.view.ReunionView;
import tn.iit.gestionstages.dto.view.StageView;
import tn.iit.gestionstages.dto.view.TableauDeBordView;
import tn.iit.gestionstages.provider.EnseignantProvider;
import tn.iit.gestionstages.provider.EntrepriseProvider;
import tn.iit.gestionstages.provider.EtudiantProvider;
import tn.iit.gestionstages.provider.ReunionProvider;
import tn.iit.gestionstages.provider.StageProvider;

/** Tableau de bord et page d'accueil. */
@Controller("dashboardWebController")
public class DashboardController {

    private final EtudiantProvider etudiants;
    private final EnseignantProvider enseignants;
    private final EntrepriseProvider entreprises;
    private final StageProvider stages;
    private final ReunionProvider reunions;
    private final Chronologie chronologie;

    public DashboardController(EtudiantProvider etudiants,
            EnseignantProvider enseignants,
            EntrepriseProvider entreprises,
            StageProvider stages,
            ReunionProvider reunions,
            Chronologie chronologie) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.stages = stages;
        this.reunions = reunions;
        this.chronologie = chronologie;
    }

    /** Rubrique mise en évidence dans le menu latéral. */
    @ModelAttribute("rubrique")
    public String rubrique() {
        return "dashboard";
    }

    @GetMapping("/")
    public String accueil() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String afficher(Model model) {
        List<StageView> tousLesStages = stages.lister();
        List<ReunionView> reunionsRecentes = reunions.lister().stream()
                .sorted(Comparator.comparing(ReunionView::dateHeure).reversed())
                .limit(5)
                .toList();
        model.addAttribute("tableau", new TableauDeBordView(
                etudiants.lister().size(),
                enseignants.lister().size(),
                entreprises.lister().size(),
                tousLesStages.size(),
                compter(tousLesStages, StatutStage.EN_COURS),
                compter(tousLesStages, StatutStage.TERMINE),
                repartition(tousLesStages),
                chronologie.pour(tousLesStages).stream().limit(6).toList(),
                reunionsRecentes));
        return "dashboard/index";
    }

    private List<RepartitionView> repartition(List<StageView> stages) {
        return Arrays.stream(StatutStage.values())
                .map(statut -> {
                    long nombre = compter(stages, statut);
                    int pourcentage = stages.isEmpty() ? 0 : Math.round(100f * nombre / stages.size());
                    return new RepartitionView(statut, nombre, pourcentage);
                })
                .toList();
    }

    private long compter(List<StageView> stages, StatutStage statut) {
        return stages.stream().filter(stage -> stage.statut() == statut).count();
    }
}
