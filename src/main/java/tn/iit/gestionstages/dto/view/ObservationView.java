package tn.iit.gestionstages.dto.view;

import java.time.LocalDate;
import tn.iit.gestionstages.dto.type.StatutRecommandation;
import tn.iit.gestionstages.dto.type.TypeObservation;

/** Observation ou recommandation telle qu'elle est affichée. */
public record ObservationView(
        Long id,
        TypeObservation type,
        Long etudiantId,
        String etudiantNom,
        Long enseignantId,
        String enseignantNom,
        LocalDate date,
        String description,
        StatutRecommandation statutRecommandation) {
    public boolean estRecommandation() {
        return type == TypeObservation.RECOMMANDATION;
    }
}
