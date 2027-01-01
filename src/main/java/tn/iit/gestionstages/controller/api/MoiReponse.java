package tn.iit.gestionstages.controller.api;

import tn.iit.gestionstages.entity.Role;

/** Utilisateur connecté, sans aucune donnée secrète. */
public record MoiReponse(String nom, String email, Role role, String roleLibelle, Long etudiantId, Long enseignantId,
                         boolean motDePasseProvisoire) {
}
