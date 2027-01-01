package tn.iit.gestionstages.controller.web.support;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.type.StatutReunion;
import tn.iit.gestionstages.dto.view.EvenementView;
import tn.iit.gestionstages.dto.view.StageView;
import tn.iit.gestionstages.provider.LivrableProvider;
import tn.iit.gestionstages.provider.ReunionProvider;
import tn.iit.gestionstages.provider.SuiviProvider;

/** Rassemble pour l'affichage les événements passés d'un stage, du plus récent au plus ancien. */
@Component
public class Chronologie {

    private static final Comparator<EvenementView> PLUS_RECENT_D_ABORD =
            Comparator.comparing(EvenementView::date).reversed();

    private final SuiviProvider suivis;
    private final ReunionProvider reunions;
    private final LivrableProvider livrables;

    public Chronologie(SuiviProvider suivis, ReunionProvider reunions, LivrableProvider livrables) {
        this.suivis = suivis;
        this.reunions = reunions;
        this.livrables = livrables;
    }

    public List<EvenementView> pour(List<StageView> stages) {
        LocalDate aujourdhui = LocalDate.now();
        List<Long> ids = stages.stream().map(StageView::id).toList();
        List<EvenementView> evenements = new ArrayList<>();

        for (StageView stage : stages) {
            evenements.add(new EvenementView(stage.dateDebut(), "bi-flag", "Début du stage de " + stage.etudiantNom(),
                    stage.titre(), stage.id()));
            suivis.trouver(stage.id()).ifPresent(suivi -> suivi.avancements().forEach(a ->
                    evenements.add(new EvenementView(a.date(), "bi-graph-up-arrow",
                            stage.etudiantNom() + " : avancement à " + a.progression() + " %",
                            a.commentaire(), stage.id()))));
        }
        reunions.lister().stream()
                .filter(r -> ids.contains(r.stageId()) && r.statut() == StatutReunion.REALISEE)
                .forEach(r -> evenements.add(new EvenementView(r.dateHeure().toLocalDate(), "bi-people",
                        "Réunion : " + r.sujet(), "Avec " + r.etudiantNom(), r.stageId())));
        livrables.lister().stream()
                .filter(l -> ids.contains(l.stageId()))
                .forEach(l -> evenements.add(new EvenementView(l.dateSoumission(), "bi-file-earmark-arrow-up",
                        "Livrable : " + l.titre(), "Déposé par " + l.etudiantNom(), l.stageId())));

        return evenements.stream()
                .filter(e -> !e.date().isAfter(aujourdhui))
                .sorted(PLUS_RECENT_D_ABORD)
                .toList();
    }
}
