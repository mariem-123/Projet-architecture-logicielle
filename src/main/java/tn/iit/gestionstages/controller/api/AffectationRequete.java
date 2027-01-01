package tn.iit.gestionstages.controller.api;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

/** Encadrant à affecter au stage désigné par l'adresse. */
public record AffectationRequete(
        @NotNull(message = "Sélectionnez l'enseignant encadrant.") Long enseignantId,
        @NotNull(message = "La date d'affectation est obligatoire.") LocalDate dateAffectation) {
}
