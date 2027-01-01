package tn.iit.gestionstages.dto.view;

import java.time.LocalDate;

/** Événement affiché dans une chronologie. */
public record EvenementView(
        LocalDate date,
        String icone,
        String titre,
        String description,
        Long stageId) {
}
