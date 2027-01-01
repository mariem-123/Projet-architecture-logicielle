package tn.iit.gestionstages.dto.view;

import tn.iit.gestionstages.entity.Role;

/** Vue administrative d'un compte ou d'une fiche pouvant recevoir un compte. */
public record CompteGestionView(Role role, Long personneId, String nomComplet, String email,
                                boolean compteExistant, boolean actif, boolean motDePasseProvisoire) {
}
