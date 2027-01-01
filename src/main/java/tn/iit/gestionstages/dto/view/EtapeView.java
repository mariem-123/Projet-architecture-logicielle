package tn.iit.gestionstages.dto.view;

import java.time.LocalDate;
import tn.iit.gestionstages.dto.type.StatutEtape;

/** Étape (jalon) du déroulement d'un stage. */
public record EtapeView(
        Long id,
        String titre,
        String description,
        LocalDate datePrevue,
        StatutEtape statut) {
}
