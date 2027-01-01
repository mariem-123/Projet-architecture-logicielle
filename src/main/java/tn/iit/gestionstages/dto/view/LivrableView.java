package tn.iit.gestionstages.dto.view;

import java.time.LocalDate;
import tn.iit.gestionstages.dto.type.StatutLivrable;

/** Livrable tel qu'il est affiché. */
public record LivrableView(
        Long id,
        String titre,
        String description,
        Long stageId,
        String stageTitre,
        Long etudiantId,
        String etudiantNom,
        LocalDate dateSoumission,
        String nomFichier,
        String url,
        StatutLivrable statut) {
    /** Dernière protection : seul un lien http(s) devient cliquable, jamais « javascript: ». */
    public boolean lienSur() {
        return url != null && url.matches("(?i)^https?://\\S+$");
    }
}
