package tn.iit.gestionstages.provider;

import java.util.Optional;

import tn.iit.gestionstages.dto.form.AvancementForm;
import tn.iit.gestionstages.dto.view.SuiviView;

public interface SuiviProvider {

    Optional<SuiviView> trouver(Long stageId);

    void declarerAvancement(Long stageId, AvancementForm form);

    void validerEtape(Long stageId, Long etapeId);
}
