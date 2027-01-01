package tn.iit.gestionstages.dto.form;

import jakarta.validation.constraints.NotNull;

public record ActivationCompteForm(@NotNull Boolean actif) {
}
