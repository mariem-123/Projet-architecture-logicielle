package tn.iit.gestionstages.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.form.EntrepriseForm;
import tn.iit.gestionstages.dto.view.EntrepriseView;
import tn.iit.gestionstages.provider.EntrepriseProvider;

/** TEMPORAIRE : à remplacer par une classe qui appelle le vrai service (voir docs/INTERFACE-SSR.md). */
@Component
class EntrepriseDemoProvider implements EntrepriseProvider {

    private final DemoDatabase base;

    EntrepriseDemoProvider(DemoDatabase base) {
        this.base = base;
    }

    @Override
    public List<EntrepriseView> lister() {
        return base.entreprises.flux().map(ligne -> versVue(ligne.getKey(), ligne.getValue())).toList();
    }

    @Override
    public Optional<EntrepriseView> trouver(Long id) {
        return Optional.ofNullable(base.entreprises.get(id)).map(form -> versVue(id, form));
    }

    @Override
    public EntrepriseView creer(EntrepriseForm form) {
        verifier(null, form);
        return versVue(base.entreprises.ajouter(form), form);
    }

    @Override
    public EntrepriseView modifier(Long id, EntrepriseForm form) {
        verifier(id, form);
        base.entreprises.remplacer(id, form);
        return versVue(id, form);
    }

    @Override
    public void supprimer(Long id) {
        DemoDatabase.exiger(base.stages.flux().noneMatch(s -> s.getValue().getEntrepriseId().equals(id)),
                "Suppression impossible : cette entreprise accueille au moins un stage.");
        base.entreprises.supprimer(id);
    }

    private void verifier(Long id, EntrepriseForm form) {
        DemoDatabase.exiger(base.entreprises.flux().noneMatch(e -> !e.getKey().equals(id)
                        && e.getValue().getNom().equalsIgnoreCase(form.getNom())),
                "Une entreprise porte déjà ce nom.");
    }

    private EntrepriseView versVue(Long id, EntrepriseForm form) {
        return new EntrepriseView(id, form.getNom(), form.getSecteur(), form.getAdresse(), form.getVille(),
                form.getEmail(), form.getTelephone(), form.getSiteWeb(), form.getResponsable());
    }
}
