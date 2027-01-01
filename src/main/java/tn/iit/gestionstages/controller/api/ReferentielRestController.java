package tn.iit.gestionstages.controller.api;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.controller.web.support.ListesDeChoix;
import tn.iit.gestionstages.dto.type.Badge;
import tn.iit.gestionstages.dto.type.StatutEtape;
import tn.iit.gestionstages.dto.type.StatutLivrable;
import tn.iit.gestionstages.dto.type.StatutRecommandation;
import tn.iit.gestionstages.dto.type.StatutReunion;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.type.TypeObservation;

@RestController
@Tag(name = "Référentiels")
public class ReferentielRestController {

    @GetMapping("/api/referentiels")
    public ReferentielReponse lister() {
        return new ReferentielReponse(ListesDeChoix.SPECIALITES, ListesDeChoix.NIVEAUX, ListesDeChoix.DEPARTEMENTS,
                Map.of("stage", statuts(StatutStage.values()),
                        "reunion", statuts(StatutReunion.values()),
                        "typeObservation", statuts(TypeObservation.values()),
                        "recommandation", statuts(StatutRecommandation.values()),
                        "livrable", statuts(StatutLivrable.values()),
                        "etape", statuts(StatutEtape.values())));
    }

    private static <E extends Enum<E> & Badge> List<ReferentielReponse.Statut> statuts(E[] valeurs) {
        return Arrays.stream(valeurs)
                .map(v -> new ReferentielReponse.Statut(v.name(), v.getLibelle(), v.getCouleur(), v.getIcone()))
                .toList();
    }
}
