package tn.iit.gestionstages.provider;

import tn.iit.gestionstages.dto.form.LivrableForm;
import tn.iit.gestionstages.dto.type.StatutLivrable;
import tn.iit.gestionstages.dto.view.LivrableView;

public interface LivrableProvider extends CrudProvider<LivrableView, LivrableForm> {

    void changerStatut(Long id, StatutLivrable statut);
}
