package tn.iit.gestionstages.provider;

import tn.iit.gestionstages.dto.form.ObservationForm;
import tn.iit.gestionstages.dto.type.StatutRecommandation;
import tn.iit.gestionstages.dto.view.ObservationView;

public interface ObservationProvider extends CrudProvider<ObservationView, ObservationForm> {

    /** Change l'état d'une recommandation. */
    void changerStatut(Long id, StatutRecommandation statut);
}
