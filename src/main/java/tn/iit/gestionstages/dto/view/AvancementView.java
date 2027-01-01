package tn.iit.gestionstages.dto.view;

import java.time.LocalDate;

/** Avancement déclaré à une date donnée. */
public record AvancementView(
        LocalDate date,
        int progression,
        String commentaire,
        String auteur) {
}
