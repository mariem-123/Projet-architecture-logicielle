package tn.iit.gestionstages.demo;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.form.AffectationForm;
import tn.iit.gestionstages.dto.form.StageForm;
import tn.iit.gestionstages.provider.AffectationProvider;

/** TEMPORAIRE : à remplacer par une classe qui appelle le vrai service (voir docs/INTERFACE-SSR.md). */
@Component
class AffectationDemoProvider implements AffectationProvider {

    private final DemoDatabase base;

    AffectationDemoProvider(DemoDatabase base) {
        this.base = base;
    }

    @Override
    public void affecter(AffectationForm form) {
        base.exigerStage(form.getStageId());
        base.exigerEnseignant(form.getEnseignantId());
        StageForm stage = base.stages.get(form.getStageId());
        DemoDatabase.exiger(stage.getEtudiantId().equals(form.getEtudiantId()),
                "Ce stage n'appartient pas à l'étudiant sélectionné.");
        stage.setEnseignantId(form.getEnseignantId());
        base.datesAffectation.put(form.getStageId(), form.getDateAffectation());
    }

    @Override
    public void retirer(Long stageId) {
        base.exigerStage(stageId);
        base.stages.get(stageId).setEnseignantId(null);
        base.datesAffectation.remove(stageId);
    }
}
