package tn.iit.gestionstages.dto.view;

import java.time.LocalDateTime;
import tn.iit.gestionstages.dto.type.StatutReunion;

/** Réunion de suivi telle qu'elle est affichée. */
public record ReunionView(
        Long id,
        Long stageId,
        String stageTitre,
        Long etudiantId,
        String etudiantNom,
        Long enseignantId,
        String enseignantNom,
        String sujet,
        LocalDateTime dateHeure,
        String lieu,
        StatutReunion statut,
        String notes) {
}
