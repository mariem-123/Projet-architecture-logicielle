package tn.iit.gestionstages.dto.view;

import java.util.List;
import tn.iit.gestionstages.dto.type.StatutEtape;

/** Données de suivi d'un stage : ses étapes et ses avancements, du plus récent au plus ancien. */
public record SuiviView(
        Long stageId,
        List<EtapeView> etapes,
        List<AvancementView> avancements) {
    public long etapesValidees() {
        return etapes.stream().filter(etape -> etape.statut() == StatutEtape.VALIDEE).count();
    }
}
