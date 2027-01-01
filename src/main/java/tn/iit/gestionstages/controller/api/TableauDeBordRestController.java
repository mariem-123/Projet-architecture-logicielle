package tn.iit.gestionstages.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.dto.view.TableauDeBordView;
import tn.iit.gestionstages.service.TableauDeBordService;

@RestController
@Tag(name = "Tableau de bord")
public class TableauDeBordRestController {

    private final TableauDeBordService tableauDeBord;

    public TableauDeBordRestController(TableauDeBordService tableauDeBord) {
        this.tableauDeBord = tableauDeBord;
    }

    @Operation(summary = "Chiffres, activité récente et réunions visibles par l'utilisateur connecté")
    @GetMapping("/api/tableau-de-bord")
    public TableauDeBordView calculer() {
        return tableauDeBord.calculer();
    }
}
