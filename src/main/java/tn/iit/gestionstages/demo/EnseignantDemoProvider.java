package tn.iit.gestionstages.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.form.EnseignantForm;
import tn.iit.gestionstages.dto.view.EnseignantView;
import tn.iit.gestionstages.provider.EnseignantProvider;

/** TEMPORAIRE : à remplacer par une classe qui appelle le vrai service (voir docs/INTERFACE-SSR.md). */
@Component
class EnseignantDemoProvider implements EnseignantProvider {

    private final DemoDatabase base;

    EnseignantDemoProvider(DemoDatabase base) {
        this.base = base;
    }

    @Override
    public List<EnseignantView> lister() {
        return base.enseignants.flux().map(ligne -> versVue(ligne.getKey(), ligne.getValue())).toList();
    }

    @Override
    public Optional<EnseignantView> trouver(Long id) {
        return Optional.ofNullable(base.enseignants.get(id)).map(form -> versVue(id, form));
    }

    @Override
    public EnseignantView creer(EnseignantForm form) {
        verifier(null, form);
        return versVue(base.enseignants.ajouter(form), form);
    }

    @Override
    public EnseignantView modifier(Long id, EnseignantForm form) {
        verifier(id, form);
        base.enseignants.remplacer(id, form);
        return versVue(id, form);
    }

    @Override
    public void supprimer(Long id) {
        DemoDatabase.exiger(base.stages.flux().noneMatch(s -> id.equals(s.getValue().getEnseignantId()))
                        && base.observations.flux().noneMatch(o -> o.getValue().getEnseignantId().equals(id)),
                "Suppression impossible : cet enseignant est lié à un stage ou à une observation.");
        base.enseignants.supprimer(id);
    }

    private void verifier(Long id, EnseignantForm form) {
        DemoDatabase.exiger(base.enseignants.flux().noneMatch(e -> !e.getKey().equals(id)
                        && e.getValue().getEmail().equalsIgnoreCase(form.getEmail())),
                "Un autre enseignant utilise déjà cette adresse e-mail.");
    }

    private EnseignantView versVue(Long id, EnseignantForm form) {
        return new EnseignantView(id, form.getPrenom(), form.getNom(), form.getEmail(), form.getTelephone(),
                form.getSpecialite(), form.getDepartement());
    }
}
