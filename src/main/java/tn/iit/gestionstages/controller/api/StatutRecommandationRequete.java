package tn.iit.gestionstages.controller.api;

import jakarta.validation.constraints.NotNull;

import tn.iit.gestionstages.dto.type.StatutRecommandation;

public record StatutRecommandationRequete(@NotNull(message = "Indiquez un statut.") StatutRecommandation statut) {
}
