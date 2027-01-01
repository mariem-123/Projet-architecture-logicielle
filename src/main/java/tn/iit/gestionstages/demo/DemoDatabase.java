package tn.iit.gestionstages.demo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.form.EnseignantForm;
import tn.iit.gestionstages.dto.form.EntrepriseForm;
import tn.iit.gestionstages.dto.form.EtudiantForm;
import tn.iit.gestionstages.dto.form.LivrableForm;
import tn.iit.gestionstages.dto.form.ObservationForm;
import tn.iit.gestionstages.dto.form.ReunionForm;
import tn.iit.gestionstages.dto.form.StageForm;
import tn.iit.gestionstages.dto.type.StatutEtape;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.provider.OperationImpossibleException;

/**
 * TEMPORAIRE : données de démonstration gardées en mémoire et perdues à chaque redémarrage.
 *
 * <p>Ce paquetage complet est à supprimer une fois les vrais services branchés
 * (voir docs/INTERFACE-SSR.md). Il ne contient ni entité JPA ni repository.</p>
 */
@Component
class DemoDatabase {

    record Avancement(Long stageId, LocalDate date, int progression, String commentaire, String auteur) {
    }

    record Etape(Long stageId, String titre, String description, LocalDate datePrevue, StatutEtape statut) {
    }

    final DemoTable<EtudiantForm> etudiants = new DemoTable<>();
    final DemoTable<EnseignantForm> enseignants = new DemoTable<>();
    final DemoTable<EntrepriseForm> entreprises = new DemoTable<>();
    final DemoTable<StageForm> stages = new DemoTable<>();
    final DemoTable<ReunionForm> reunions = new DemoTable<>();
    final DemoTable<ObservationForm> observations = new DemoTable<>();
    final DemoTable<LivrableForm> livrables = new DemoTable<>();
    final DemoTable<Avancement> avancements = new DemoTable<>();
    final DemoTable<Etape> etapes = new DemoTable<>();

    /** Date d'affectation de l'encadrant, par identifiant de stage. */
    final Map<Long, LocalDate> datesAffectation = new ConcurrentHashMap<>();

    DemoDatabase() {
        DemoDonnees.remplir(this);
    }

    // --- Lectures partagées par les fournisseurs de démonstration ---

    String nomEtudiant(Long id) {
        EtudiantForm etudiant = etudiants.get(id);
        return etudiant == null ? null : etudiant.getPrenom() + " " + etudiant.getNom();
    }

    String nomEnseignant(Long id) {
        EnseignantForm enseignant = enseignants.get(id);
        return enseignant == null ? null : enseignant.getPrenom() + " " + enseignant.getNom();
    }

    int progression(Long stageId) {
        return avancements.flux()
                .map(Map.Entry::getValue)
                .filter(avancement -> avancement.stageId().equals(stageId))
                .reduce((ancien, recent) -> recent)
                .map(Avancement::progression)
                .orElse(0);
    }

    /** Un stage en cours l'emporte ; sinon, le stage le plus récent donne le statut de l'étudiant. */
    StatutStage statutEtudiant(Long etudiantId) {
        return stages.flux()
                .map(Map.Entry::getValue)
                .filter(stage -> stage.getEtudiantId().equals(etudiantId))
                .max(Comparator.comparing((StageForm stage) -> stage.getStatut() == StatutStage.EN_COURS)
                        .thenComparing(StageForm::getDateDebut))
                .map(StageForm::getStatut)
                .orElse(null);
    }

    // --- Écritures partagées ---

    /** Enregistre un nouveau stage avec ses quatre étapes types. */
    Long ajouterStage(StageForm stage) {
        Long id = stages.ajouter(stage);
        majAffectation(id, null, stage.getEnseignantId());
        LocalDate debut = stage.getDateDebut();
        long duree = ChronoUnit.DAYS.between(debut, stage.getDateFin());
        etapes.ajouter(new Etape(id, "Cadrage du sujet", "Objectifs, planning et cahier des charges validés.",
                debut.plusDays(duree / 6), StatutEtape.EN_COURS));
        etapes.ajouter(new Etape(id, "Bilan de mi-parcours", "Point sur les réalisations et les difficultés.",
                debut.plusDays(duree / 2), StatutEtape.A_VENIR));
        etapes.ajouter(new Etape(id, "Remise du rapport", "Version finale du rapport de stage.",
                debut.plusDays(duree * 5 / 6), StatutEtape.A_VENIR));
        etapes.ajouter(new Etape(id, "Soutenance", "Présentation du travail devant le jury.",
                stage.getDateFin(), StatutEtape.A_VENIR));
        return id;
    }

    /** Garde la date existante si l'encadrant ne change pas. */
    void majAffectation(Long stageId, Long ancienEnseignant, Long nouvelEnseignant) {
        if (nouvelEnseignant == null) {
            datesAffectation.remove(stageId);
        } else if (!Objects.equals(ancienEnseignant, nouvelEnseignant)) {
            datesAffectation.put(stageId, LocalDate.now());
        }
    }

    // --- Contrôles simples, pour rendre la démonstration réaliste ---

    static void exiger(boolean condition, String message) {
        if (!condition) {
            throw new OperationImpossibleException(message);
        }
    }

    void exigerStage(Long stageId) {
        exiger(stages.contient(stageId), "Le stage sélectionné n'existe plus.");
    }

    void exigerEtudiant(Long etudiantId) {
        exiger(etudiants.contient(etudiantId), "L'étudiant sélectionné n'existe plus.");
    }

    void exigerEnseignant(Long enseignantId) {
        exiger(enseignants.contient(enseignantId), "L'enseignant sélectionné n'existe plus.");
    }
}
