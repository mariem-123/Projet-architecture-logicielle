package tn.iit.gestionstages.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.form.StageForm;
import tn.iit.gestionstages.dto.view.StageView;
import tn.iit.gestionstages.provider.StageProvider;

/** TEMPORAIRE : à remplacer par une classe qui appelle le vrai service (voir docs/INTERFACE-SSR.md). */
@Component
class StageDemoProvider implements StageProvider {

    private final DemoDatabase base;

    StageDemoProvider(DemoDatabase base) {
        this.base = base;
    }

    @Override
    public List<StageView> lister() {
        return base.stages.flux().map(ligne -> versVue(ligne.getKey(), ligne.getValue())).toList();
    }

    @Override
    public Optional<StageView> trouver(Long id) {
        return Optional.ofNullable(base.stages.get(id)).map(form -> versVue(id, form));
    }

    @Override
    public StageView creer(StageForm form) {
        verifier(form);
        return versVue(base.ajouterStage(form), form);
    }

    @Override
    public StageView modifier(Long id, StageForm form) {
        verifier(form);
        base.majAffectation(id, base.stages.get(id).getEnseignantId(), form.getEnseignantId());
        base.stages.remplacer(id, form);
        return versVue(id, form);
    }

    @Override
    public void supprimer(Long id) {
        DemoDatabase.exiger(base.reunions.flux().noneMatch(r -> r.getValue().getStageId().equals(id))
                        && base.livrables.flux().noneMatch(l -> l.getValue().getStageId().equals(id))
                        && base.avancements.flux().noneMatch(a -> a.getValue().stageId().equals(id)),
                "Suppression impossible : ce stage possède déjà un suivi. Passez-le plutôt au statut « Annulé ».");
        base.stages.supprimer(id);
        base.datesAffectation.remove(id);
        base.etapes.flux().filter(e -> e.getValue().stageId().equals(id))
                .forEach(e -> base.etapes.supprimer(e.getKey()));
    }

    private void verifier(StageForm form) {
        base.exigerEtudiant(form.getEtudiantId());
        DemoDatabase.exiger(base.entreprises.contient(form.getEntrepriseId()),
                "L'entreprise sélectionnée n'existe plus.");
        if (form.getEnseignantId() != null) {
            base.exigerEnseignant(form.getEnseignantId());
        }
    }

    private StageView versVue(Long id, StageForm form) {
        return new StageView(id, form.getTitre(), form.getDescription(),
                form.getEtudiantId(), base.nomEtudiant(form.getEtudiantId()),
                form.getEntrepriseId(), base.entreprises.get(form.getEntrepriseId()).getNom(),
                form.getEnseignantId(), base.nomEnseignant(form.getEnseignantId()), base.datesAffectation.get(id),
                form.getDateDebut(), form.getDateFin(), form.getStatut(), base.progression(id));
    }
}
