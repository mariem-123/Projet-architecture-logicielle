package tn.iit.gestionstages.dto.view;

import tn.iit.gestionstages.dto.type.StatutStage;

/** Part d'un statut dans l'ensemble des stages (graphique du tableau de bord). */
public record RepartitionView(
        StatutStage statut,
        long nombre,
        int pourcentage) {
}
