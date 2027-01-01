package tn.iit.gestionstages.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.form.ReunionForm;
import tn.iit.gestionstages.dto.form.StageForm;
import tn.iit.gestionstages.dto.view.ReunionView;
import tn.iit.gestionstages.provider.ReunionProvider;

/** TEMPORAIRE : à remplacer par une classe qui appelle le vrai service (voir docs/INTERFACE-SSR.md). */
@Component
class ReunionDemoProvider implements ReunionProvider {

    private final DemoDatabase base;

    ReunionDemoProvider(DemoDatabase base) {
        this.base = base;
    }

    @Override
    public List<ReunionView> lister() {
        return base.reunions.flux().map(ligne -> versVue(ligne.getKey(), ligne.getValue())).toList();
    }

    @Override
    public Optional<ReunionView> trouver(Long id) {
        return Optional.ofNullable(base.reunions.get(id)).map(form -> versVue(id, form));
    }

    @Override
    public ReunionView creer(ReunionForm form) {
        base.exigerStage(form.getStageId());
        return versVue(base.reunions.ajouter(form), form);
    }

    @Override
    public ReunionView modifier(Long id, ReunionForm form) {
        base.exigerStage(form.getStageId());
        base.reunions.remplacer(id, form);
        return versVue(id, form);
    }

    @Override
    public void supprimer(Long id) {
        base.reunions.supprimer(id);
    }

    private ReunionView versVue(Long id, ReunionForm form) {
        StageForm stage = base.stages.get(form.getStageId());
        return new ReunionView(id, form.getStageId(), stage.getTitre(),
                stage.getEtudiantId(), base.nomEtudiant(stage.getEtudiantId()),
                stage.getEnseignantId(), base.nomEnseignant(stage.getEnseignantId()),
                form.getSujet(), form.getDateHeure(), form.getLieu(), form.getStatut(), form.getNotes());
    }
}
