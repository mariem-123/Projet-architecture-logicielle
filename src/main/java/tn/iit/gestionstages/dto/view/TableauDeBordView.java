package tn.iit.gestionstages.dto.view;

import java.util.List;

/** Indicateurs et listes du tableau de bord. */
public record TableauDeBordView(
        int etudiants,
        int enseignants,
        int entreprises,
        int stages,
        long stagesEnCours,
        long stagesTermines,
        List<RepartitionView> repartition,
        List<EvenementView> activites,
        List<ReunionView> reunions) {
}
