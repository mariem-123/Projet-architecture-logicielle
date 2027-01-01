package tn.iit.gestionstages.dto.view;

import java.time.LocalDate;
import tn.iit.gestionstages.dto.type.StatutStage;

/** Stage tel qu'il est affiché. L'enseignant et la date d'affectation valent {@code null} sans encadrant. */
public record StageView(
        Long id,
        String titre,
        String description,
        Long etudiantId,
        String etudiantNom,
        Long entrepriseId,
        String entrepriseNom,
        Long enseignantId,
        String enseignantNom,
        LocalDate dateAffectation,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutStage statut,
        int progression) {
}
