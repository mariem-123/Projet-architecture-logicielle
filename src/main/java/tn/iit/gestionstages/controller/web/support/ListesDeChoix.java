package tn.iit.gestionstages.controller.web.support;

import java.util.List;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.view.OptionView;
import tn.iit.gestionstages.provider.EnseignantProvider;
import tn.iit.gestionstages.provider.EntrepriseProvider;
import tn.iit.gestionstages.provider.EtudiantProvider;
import tn.iit.gestionstages.provider.StageProvider;

/** Prépare le contenu des listes déroulantes des formulaires. */
@Component
public class ListesDeChoix {

    public static final List<String> SPECIALITES = List.of("Génie logiciel", "Science des données",
            "Réseaux et sécurité", "Informatique industrielle");

    public static final List<String> NIVEAUX = List.of("Licence 1", "Licence 2", "Licence 3", "Master 1", "Master 2",
            "Ingénieur 1", "Ingénieur 2", "Ingénieur 3");

    public static final List<String> DEPARTEMENTS = List.of("Informatique", "Télécommunications",
            "Génie électrique", "Management");

    private final EtudiantProvider etudiants;
    private final EnseignantProvider enseignants;
    private final EntrepriseProvider entreprises;
    private final StageProvider stages;

    public ListesDeChoix(EtudiantProvider etudiants, EnseignantProvider enseignants,
                         EntrepriseProvider entreprises, StageProvider stages) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.stages = stages;
    }

    public List<OptionView> etudiants() {
        return etudiants.lister().stream()
                .map(e -> new OptionView(e.id(), e.nomComplet() + " (" + e.numeroEtudiant() + ")", null))
                .toList();
    }

    public List<OptionView> enseignants() {
        return enseignants.lister().stream()
                .map(e -> new OptionView(e.id(), e.nomComplet() + " – " + e.specialite(), null))
                .toList();
    }

    public List<OptionView> entreprises() {
        return entreprises.lister().stream()
                .map(e -> new OptionView(e.id(), e.nom() + " – " + e.ville(), null))
                .toList();
    }

    public List<OptionView> stages() {
        return stages.lister().stream()
                .map(s -> new OptionView(s.id(), s.titre() + " – " + s.etudiantNom(), s.etudiantId()))
                .toList();
    }
}
