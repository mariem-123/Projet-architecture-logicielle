package tn.iit.gestionstages.demo;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.demo.DemoDatabase.Avancement;
import tn.iit.gestionstages.demo.DemoDatabase.Etape;
import tn.iit.gestionstages.dto.form.AvancementForm;
import tn.iit.gestionstages.dto.form.StageForm;
import tn.iit.gestionstages.dto.type.StatutEtape;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.view.AvancementView;
import tn.iit.gestionstages.dto.view.EtapeView;
import tn.iit.gestionstages.dto.view.SuiviView;
import tn.iit.gestionstages.provider.SuiviProvider;

/** TEMPORAIRE : à remplacer par une classe qui appelle le vrai service (voir docs/INTERFACE-SSR.md). */
@Component
class SuiviDemoProvider implements SuiviProvider {

    private final DemoDatabase base;

    SuiviDemoProvider(DemoDatabase base) {
        this.base = base;
    }

    @Override
    public Optional<SuiviView> trouver(Long stageId) {
        if (!base.stages.contient(stageId)) {
            return Optional.empty();
        }
        List<EtapeView> etapes = etapesDuStage(stageId).stream()
                .map(ligne -> versVue(ligne.getKey(), ligne.getValue()))
                .toList();
        List<AvancementView> avancements = base.avancements.flux()
                .map(Map.Entry::getValue)
                .filter(a -> a.stageId().equals(stageId))
                .map(a -> new AvancementView(a.date(), a.progression(), a.commentaire(), a.auteur()))
                .collect(Collectors.toList());
        Collections.reverse(avancements);
        return Optional.of(new SuiviView(stageId, etapes, avancements));
    }

    @Override
    public void declarerAvancement(Long stageId, AvancementForm form) {
        StageForm stage = stageEnCours(stageId);
        base.avancements.ajouter(new Avancement(stageId, LocalDate.now(), form.getProgression(),
                form.getCommentaire(), base.nomEtudiant(stage.getEtudiantId())));
    }

    /** Valide l'étape courante, puis ouvre la suivante. */
    @Override
    public void validerEtape(Long stageId, Long etapeId) {
        stageEnCours(stageId);
        List<Map.Entry<Long, Etape>> etapes = etapesDuStage(stageId);
        for (int i = 0; i < etapes.size(); i++) {
            Etape etape = etapes.get(i).getValue();
            if (etapes.get(i).getKey().equals(etapeId)) {
                DemoDatabase.exiger(etape.statut() == StatutEtape.EN_COURS,
                        "Seule l'étape en cours peut être validée.");
                changerStatut(etapeId, etape, StatutEtape.VALIDEE);
                if (i + 1 < etapes.size()) {
                    changerStatut(etapes.get(i + 1).getKey(), etapes.get(i + 1).getValue(), StatutEtape.EN_COURS);
                }
                return;
            }
        }
        DemoDatabase.exiger(false, "Cette étape n'existe pas pour ce stage.");
    }

    private StageForm stageEnCours(Long stageId) {
        base.exigerStage(stageId);
        StageForm stage = base.stages.get(stageId);
        DemoDatabase.exiger(stage.getStatut() == StatutStage.EN_COURS,
                "Le suivi ne peut être modifié que pour un stage en cours.");
        return stage;
    }

    private void changerStatut(Long id, Etape etape, StatutEtape statut) {
        base.etapes.remplacer(id, new Etape(etape.stageId(), etape.titre(), etape.description(),
                etape.datePrevue(), statut));
    }

    private List<Map.Entry<Long, Etape>> etapesDuStage(Long stageId) {
        return base.etapes.flux().filter(ligne -> ligne.getValue().stageId().equals(stageId)).toList();
    }

    private EtapeView versVue(Long id, Etape etape) {
        return new EtapeView(id, etape.titre(), etape.description(), etape.datePrevue(), etape.statut());
    }
}
