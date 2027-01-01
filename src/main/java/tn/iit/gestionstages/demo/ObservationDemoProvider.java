package tn.iit.gestionstages.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.form.ObservationForm;
import tn.iit.gestionstages.dto.type.StatutRecommandation;
import tn.iit.gestionstages.dto.type.TypeObservation;
import tn.iit.gestionstages.dto.view.ObservationView;
import tn.iit.gestionstages.provider.ObservationProvider;

/** TEMPORAIRE : à remplacer par une classe qui appelle le vrai service (voir docs/INTERFACE-SSR.md). */
@Component
class ObservationDemoProvider implements ObservationProvider {

    private final DemoDatabase base;

    ObservationDemoProvider(DemoDatabase base) {
        this.base = base;
    }

    @Override
    public List<ObservationView> lister() {
        return base.observations.flux().map(ligne -> versVue(ligne.getKey(), ligne.getValue())).toList();
    }

    @Override
    public Optional<ObservationView> trouver(Long id) {
        return Optional.ofNullable(base.observations.get(id)).map(form -> versVue(id, form));
    }

    @Override
    public ObservationView creer(ObservationForm form) {
        verifier(form);
        return versVue(base.observations.ajouter(form), form);
    }

    @Override
    public ObservationView modifier(Long id, ObservationForm form) {
        verifier(form);
        base.observations.remplacer(id, form);
        return versVue(id, form);
    }

    @Override
    public void supprimer(Long id) {
        base.observations.supprimer(id);
    }

    @Override
    public void changerStatut(Long id, StatutRecommandation statut) {
        ObservationForm form = base.observations.get(id);
        DemoDatabase.exiger(form.getType() == TypeObservation.RECOMMANDATION,
                "Seule une recommandation possède un statut.");
        form.setStatutRecommandation(statut);
    }

    private void verifier(ObservationForm form) {
        base.exigerEtudiant(form.getEtudiantId());
        base.exigerEnseignant(form.getEnseignantId());
    }

    private ObservationView versVue(Long id, ObservationForm form) {
        return new ObservationView(id, form.getType(),
                form.getEtudiantId(), base.nomEtudiant(form.getEtudiantId()),
                form.getEnseignantId(), base.nomEnseignant(form.getEnseignantId()),
                form.getDate(), form.getDescription(), form.getStatutRecommandation());
    }
}
