package tn.iit.gestionstages.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.form.EtudiantForm;
import tn.iit.gestionstages.dto.view.EtudiantView;
import tn.iit.gestionstages.provider.EtudiantProvider;

/** TEMPORAIRE : à remplacer par une classe qui appelle le vrai service (voir docs/INTERFACE-SSR.md). */
@Component
class EtudiantDemoProvider implements EtudiantProvider {

    private final DemoDatabase base;

    EtudiantDemoProvider(DemoDatabase base) {
        this.base = base;
    }

    @Override
    public List<EtudiantView> lister() {
        return base.etudiants.flux().map(ligne -> versVue(ligne.getKey(), ligne.getValue())).toList();
    }

    @Override
    public Optional<EtudiantView> trouver(Long id) {
        return Optional.ofNullable(base.etudiants.get(id)).map(form -> versVue(id, form));
    }

    @Override
    public EtudiantView creer(EtudiantForm form) {
        verifier(null, form);
        return versVue(base.etudiants.ajouter(form), form);
    }

    @Override
    public EtudiantView modifier(Long id, EtudiantForm form) {
        verifier(id, form);
        base.etudiants.remplacer(id, form);
        return versVue(id, form);
    }

    @Override
    public void supprimer(Long id) {
        DemoDatabase.exiger(base.stages.flux().noneMatch(s -> s.getValue().getEtudiantId().equals(id))
                        && base.observations.flux().noneMatch(o -> o.getValue().getEtudiantId().equals(id)),
                "Suppression impossible : cet étudiant est lié à un stage ou à une observation.");
        base.etudiants.supprimer(id);
    }

    private void verifier(Long id, EtudiantForm form) {
        DemoDatabase.exiger(base.etudiants.flux().noneMatch(e -> !e.getKey().equals(id)
                        && e.getValue().getEmail().equalsIgnoreCase(form.getEmail())),
                "Un autre étudiant utilise déjà cette adresse e-mail.");
        DemoDatabase.exiger(base.etudiants.flux().noneMatch(e -> !e.getKey().equals(id)
                        && e.getValue().getNumeroEtudiant().equalsIgnoreCase(form.getNumeroEtudiant())),
                "Un autre étudiant utilise déjà ce numéro étudiant.");
    }

    private EtudiantView versVue(Long id, EtudiantForm form) {
        return new EtudiantView(id, form.getPrenom(), form.getNom(), form.getEmail(), form.getTelephone(),
                form.getNumeroEtudiant(), form.getSpecialite(), form.getNiveau(), base.statutEtudiant(id));
    }
}
