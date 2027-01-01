package tn.iit.gestionstages.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.form.LivrableForm;
import tn.iit.gestionstages.dto.form.StageForm;
import tn.iit.gestionstages.dto.type.StatutLivrable;
import tn.iit.gestionstages.dto.view.LivrableView;
import tn.iit.gestionstages.provider.LivrableProvider;

/** TEMPORAIRE : à remplacer par une classe qui appelle le vrai service (voir docs/INTERFACE-SSR.md). */
@Component
class LivrableDemoProvider implements LivrableProvider {

    private final DemoDatabase base;

    LivrableDemoProvider(DemoDatabase base) {
        this.base = base;
    }

    @Override
    public List<LivrableView> lister() {
        return base.livrables.flux().map(ligne -> versVue(ligne.getKey(), ligne.getValue())).toList();
    }

    @Override
    public Optional<LivrableView> trouver(Long id) {
        return Optional.ofNullable(base.livrables.get(id)).map(form -> versVue(id, form));
    }

    @Override
    public LivrableView creer(LivrableForm form) {
        base.exigerStage(form.getStageId());
        return versVue(base.livrables.ajouter(form), form);
    }

    @Override
    public LivrableView modifier(Long id, LivrableForm form) {
        base.exigerStage(form.getStageId());
        base.livrables.remplacer(id, form);
        return versVue(id, form);
    }

    @Override
    public void supprimer(Long id) {
        base.livrables.supprimer(id);
    }

    @Override
    public void changerStatut(Long id, StatutLivrable statut) {
        base.livrables.get(id).setStatut(statut);
    }

    private LivrableView versVue(Long id, LivrableForm form) {
        StageForm stage = base.stages.get(form.getStageId());
        return new LivrableView(id, form.getTitre(), form.getDescription(), form.getStageId(), stage.getTitre(),
                stage.getEtudiantId(), base.nomEtudiant(stage.getEtudiantId()),
                form.getDateSoumission(), form.getNomFichier(), form.getUrl(), form.getStatut());
    }
}
