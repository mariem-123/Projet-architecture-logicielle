package tn.iit.gestionstages.controller.api;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tn.iit.gestionstages.support.TestIntegration;

class ApiRestTest extends TestIntegration {

    private static final String ETUDIANT = """
            {"prenom":"Api","nom":"Test","email":"%s","telephone":"20 123 456",
             "numeroEtudiant":"IIT-2024-088","specialite":"Génie logiciel","niveau":"Master 1"}""";

    private MockMvc admin;

    @BeforeEach
    void preparer() {
        admin = connecte(ADMIN);
    }

    @ParameterizedTest
    @CsvSource({"etudiants,14", "enseignants,6", "entreprises,7", "stages,11", "reunions,8", "observations,7",
            "livrables,7"})
    void chaqueRessourceSeListeEtSeLit(String ressource, int total) throws Exception {
        admin.perform(get("/api/" + ressource)).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(total));
        admin.perform(get("/api/" + ressource + "/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
        admin.perform(get("/api/" + ressource + "/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void rechercheFiltresEtPagination() throws Exception {
        admin.perform(get("/api/etudiants?taille=5&page=3")).andExpect(jsonPath("$.contenu", hasSize(4)))
                .andExpect(jsonPath("$.totalPages").value(3));
        admin.perform(get("/api/etudiants").param("q", "gharbi")).andExpect(jsonPath("$.totalElements").value(1));
        admin.perform(get("/api/stages?statut=EN_COURS")).andExpect(jsonPath("$.totalElements").value(5));
        admin.perform(get("/api/stages?statut=INCONNU")).andExpect(status().isBadRequest());
    }

    @Test
    void cycleCompletDUnEtudiant() throws Exception {
        admin.perform(json(post("/api/etudiants"), ETUDIANT.formatted("api@example.com")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/etudiants/15")));
        admin.perform(json(put("/api/etudiants/15"), ETUDIANT.formatted("api2@example.com")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("api2@example.com"));
        admin.perform(delete("/api/etudiants/15")).andExpect(status().isNoContent());
        admin.perform(get("/api/etudiants/15")).andExpect(status().isNotFound());
    }

    @Test
    void lesErreursSontDecritesEnJson() throws Exception {
        admin.perform(json(post("/api/etudiants"), ETUDIANT.formatted("pas-un-email")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.email").exists());
        admin.perform(json(post("/api/etudiants"), ETUDIANT.formatted("yasmine.trabelsi@etudiant.example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Un autre étudiant utilise déjà cette adresse e-mail."));
        admin.perform(json(post("/api/etudiants"), "{")).andExpect(status().isBadRequest());
        admin.perform(delete("/api/entreprises/1")).andExpect(status().isConflict());
    }

    @Test
    void affectationEtSuiviDUnStage() throws Exception {
        admin.perform(json(put("/api/stages/7/affectation"), "{\"enseignantId\":6,\"dateAffectation\":\"2026-12-01\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.enseignantNom").value("Tarek Ellouze"));
        admin.perform(delete("/api/stages/7/affectation")).andExpect(status().isNoContent());

        MockMvc etudiante = connecte(ETUDIANTE);
        etudiante.perform(json(post("/api/stages/1/avancements"), "{\"progression\":70,\"commentaire\":\"Fait\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.avancements[0].progression").value(70));
        etudiante.perform(post("/api/stages/1/etapes/3/validation")).andExpect(status().isForbidden());
        connecte(ENSEIGNANTE).perform(post("/api/stages/1/etapes/3/validation"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.etapes[2].statut").value("VALIDEE"))
                .andExpect(jsonPath("$.etapes[3].statut").value("EN_COURS"));
    }

    @Test
    void lesStatutsSontReservesALEncadrant() throws Exception {
        String valide = "{\"statut\":\"VALIDE\"}";
        connecte(ETUDIANTE).perform(json(patch("/api/livrables/2/statut"), valide)).andExpect(status().isForbidden());
        connecte(ENSEIGNANTE).perform(json(patch("/api/livrables/2/statut"), valide))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("VALIDE"));
        // Livrable d'un étudiant suivi par un collègue : invisible.
        connecte(ENSEIGNANTE).perform(json(patch("/api/livrables/3/statut"), valide)).andExpect(status().isNotFound());
    }

    @Test
    void lApiAppliqueLesMemesLimitesQueLesPages() throws Exception {
        MockMvc etudiante = connecte(ETUDIANTE);
        etudiante.perform(get("/api/stages")).andExpect(jsonPath("$.totalElements").value(1));
        etudiante.perform(get("/api/etudiants")).andExpect(jsonPath("$.totalElements").value(1));
        etudiante.perform(get("/api/stages/2")).andExpect(status().isNotFound());
        etudiante.perform(json(post("/api/etudiants"), ETUDIANT.formatted("x@example.com")))
                .andExpect(status().isForbidden());
        etudiante.perform(delete("/api/stages/1")).andExpect(status().isForbidden());
        etudiante.perform(get("/api/moi")).andExpect(jsonPath("$.role").value("ETUDIANT"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }

    @Test
    void tableauDeBordEtDocumentation() throws Exception {
        admin.perform(get("/api/tableau-de-bord")).andExpect(jsonPath("$.stagesEnCours").value(5));
        connecte(ENSEIGNANTE).perform(get("/api/tableau-de-bord")).andExpect(jsonPath("$.stages").value(2));
        admin.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/stages/{id}/suivi']").exists());
    }

    @Test
    void lInterfaceCsrEtSesReferentielsSontServis() throws Exception {
        anonyme().perform(get("/app/")).andExpect(status().isOk())
                .andExpect(forwardedUrl("/app/index.html"));
        anonyme().perform(get("/app/js/app.js")).andExpect(status().isOk());
        anonyme().perform(get("/api/referentiels")).andExpect(status().isUnauthorized());
        connecte(ETUDIANTE).perform(get("/api/referentiels")).andExpect(status().isOk())
                .andExpect(jsonPath("$.statuts.stage", hasSize(4)))
                .andExpect(jsonPath("$.statuts.livrable[0].libelle").value("Soumis"));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder requete, String corps) {
        return requete.contentType(MediaType.APPLICATION_JSON).content(corps);
    }
}
