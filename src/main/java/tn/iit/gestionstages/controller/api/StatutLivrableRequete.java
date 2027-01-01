package tn.iit.gestionstages.controller.api;

import jakarta.validation.constraints.NotNull;

import tn.iit.gestionstages.dto.type.StatutLivrable;

public record StatutLivrableRequete(@NotNull(message = "Indiquez un statut.") StatutLivrable statut) {
}
