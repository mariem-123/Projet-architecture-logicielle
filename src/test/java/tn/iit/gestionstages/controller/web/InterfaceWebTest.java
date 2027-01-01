package tn.iit.gestionstages.controller.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.net.URI;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** Vérifie toutes les pages SSR avec les données de démonstration, remises à zéro après chaque test. */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class InterfaceWebTest {

    private static final Pattern LIEN = Pattern.compile("(?:href|src)=\"(/[^\"]*)\"");

    @Autowired
    private WebApplicationContext contexte;

    private MockMvc mvc;

    @BeforeEach
    void preparer() {
        mvc = MockMvcBuilders.webAppContextSetup(contexte).build();
    }

    /** Parcourt le site comme un robot : chaque lien et chaque fichier statique doit répondre 200. */
    @Test
    void aucunLienInterneNestCasse() throws Exception {
        Set<String> vus = new HashSet<>(Set.of("/dashboard"));
        Deque<String> aVisiter = new ArrayDeque<>(vus);
        while (!aVisiter.isEmpty()) {
            String url = aVisiter.pop();
            MvcResult reponse = mvc.perform(get(URI.create(url))).andReturn();
            assertThat(reponse.getResponse().getStatus()).as(url).isEqualTo(200);
            String type = reponse.getResponse().getContentType();
            if (type == null || !type.startsWith("text/html")) {
                continue;
            }
            Matcher lien = LIEN.matcher(reponse.getResponse().getContentAsString());
            while (lien.find()) {
                String cible = lien.group(1).replace("&amp;", "&");
                if (vus.add(cible)) {
                    aVisiter.push(cible);
                }
            }
        }
        assertThat(vus).contains("/etudiants", "/enseignants", "/entreprises", "/stages", "/affectations",
                "/stages/suivi", "/reunions", "/observations", "/livrables", "/stages/1/suivi",
                "/etudiants?page=2", "/css/style.css", "/webjars/bootstrap/css/bootstrap.min.css");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/etudiants", "/enseignants", "/entreprises", "/stages", "/affectations", "/reunions",
            "/observations", "/livrables"})
    void unFormulaireVideEstRefuseAvecDesErreurs(String rubrique) throws Exception {
        mvc.perform(post(rubrique + "/ajouter"))
                .andExpect(status().isOk())
                .andExpect(view().name(rubrique.substring(1) + "/form"))
                .andExpect(model().attributeHasErrors("form"))
                .andExpect(content().string(containsString("Le formulaire contient des erreurs")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/etudiants/999", "/enseignants/999", "/entreprises/999", "/stages/999",
            "/stages/999/suivi", "/reunions/999", "/observations/999/modifier", "/livrables/999/modifier"})
    void unElementAbsentRenvoie404(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void lAccueilRedirigeVersLeTableauDeBord() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void laRechercheIgnoreLesAccentsEtGardeLesFiltres() throws Exception {
        mvc.perform(get("/etudiants").param("q", "INÈS"))
                .andExpect(content().string(containsString("Ines Gharbi")))
                .andExpect(content().string(not(containsString("Yasmine Trabelsi"))));
        mvc.perform(get("/etudiants").param("q", "iit-2024").param("page", "2"))
                .andExpect(content().string(containsString("/etudiants?page=1&amp;q=iit-2024")))
                .andExpect(content().string(containsString("9 à 14 sur 14")));
        mvc.perform(get("/stages").param("statut", "ANNULE"))
                .andExpect(content().string(containsString("1 à 1 sur 1")));
    }

    @Test
    void cycleCompletDunEtudiant() throws Exception {
        mvc.perform(post("/etudiants/ajouter").param("prenom", "Test").param("nom", "Nouveau")
                        .param("email", "test.nouveau@example.com").param("telephone", "20 123 456")
                        .param("numeroEtudiant", "IIT-2024-099").param("specialite", "Génie logiciel")
                        .param("niveau", "Master 1"))
                .andExpect(redirectedUrl("/etudiants"))
                .andExpect(flash().attribute("succes", "Étudiant ajouté avec succès."));
        mvc.perform(get("/etudiants/15")).andExpect(content().string(containsString("Test Nouveau")));
        mvc.perform(post("/etudiants/15/modifier").param("prenom", "Test").param("nom", "Corrigé")
                        .param("email", "test.nouveau@example.com").param("telephone", "20 123 456")
                        .param("numeroEtudiant", "IIT-2024-099").param("specialite", "Génie logiciel")
                        .param("niveau", "Master 1"))
                .andExpect(redirectedUrl("/etudiants/15"));
        mvc.perform(get("/etudiants/15")).andExpect(content().string(containsString("Test Corrigé")));
        mvc.perform(post("/etudiants/15/supprimer")).andExpect(flash().attributeExists("succes"));
        mvc.perform(get("/etudiants/15")).andExpect(status().isNotFound());
    }

    @Test
    void unRefusMetierGardeLaSaisieEtAfficheLeMessage() throws Exception {
        mvc.perform(post("/etudiants/ajouter").param("prenom", "Double").param("nom", "Compte")
                        .param("email", "yasmine.trabelsi@etudiant.example.com").param("telephone", "20 123 456")
                        .param("numeroEtudiant", "IIT-2024-098").param("specialite", "Génie logiciel")
                        .param("niveau", "Master 1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Un autre étudiant utilise déjà cette adresse e-mail.")))
                .andExpect(content().string(containsString("value=\"Double\"")));
        mvc.perform(post("/etudiants/1/supprimer")).andExpect(flash().attributeExists("erreur"));
    }

    @Test
    void ajoutsEtModificationsDesAutresRubriques() throws Exception {
        for (String url : new String[] {"/enseignants/ajouter", "/enseignants/1/modifier"}) {
            mvc.perform(post(url).param("prenom", "A").param("nom", "B").param("email", url.length() + "@example.com")
                            .param("telephone", "71 123 456").param("specialite", "Web")
                            .param("departement", "Informatique"))
                    .andExpect(flash().attributeExists("succes"));
        }
        for (String url : new String[] {"/entreprises/ajouter", "/entreprises/1/modifier"}) {
            mvc.perform(post(url).param("nom", "Société " + url.length()).param("secteur", "Web")
                            .param("adresse", "1 rue A").param("ville", "Sfax").param("email", "a@example.com")
                            .param("telephone", "71 123 456").param("siteWeb", "").param("responsable", "C D"))
                    .andExpect(flash().attributeExists("succes"));
        }
        for (String url : new String[] {"/stages/ajouter", "/stages/1/modifier"}) {
            mvc.perform(post(url).param("titre", "Stage test").param("etudiantId", "14").param("entrepriseId", "1")
                            .param("enseignantId", "").param("dateDebut", "2027-02-01").param("dateFin", "2027-05-01")
                            .param("description", "Essai").param("statut", "EN_ATTENTE"))
                    .andExpect(flash().attributeExists("succes"));
        }
        for (String url : new String[] {"/reunions/ajouter", "/reunions/1/modifier"}) {
            mvc.perform(post(url).param("stageId", "1").param("sujet", "Point").param("dateHeure", "2027-02-01T10:30")
                            .param("lieu", "Salle 1").param("statut", "PLANIFIEE").param("notes", ""))
                    .andExpect(flash().attributeExists("succes"));
        }
        for (String url : new String[] {"/observations/ajouter", "/observations/2/modifier"}) {
            mvc.perform(post(url).param("type", "RECOMMANDATION").param("etudiantId", "1").param("enseignantId", "1")
                            .param("date", "2026-10-01").param("description", "Conseil")
                            .param("statutRecommandation", "A_TRAITER"))
                    .andExpect(flash().attributeExists("succes"));
        }
        for (String url : new String[] {"/livrables/ajouter", "/livrables/1/modifier"}) {
            mvc.perform(post(url).param("titre", "Rapport").param("stageId", "1").param("dateSoumission", "2026-10-01")
                            .param("url", "https://example.com/a?b=c").param("statut", "SOUMIS"))
                    .andExpect(flash().attributeExists("succes"));
        }
    }

    @ParameterizedTest
    @CsvSource({"/enseignants/6", "/entreprises/7", "/stages/9", "/reunions/1", "/observations/1", "/livrables/1",
            "/affectations/1"})
    void chaqueRubriquePermetLaSuppression(String url) throws Exception {
        // L'entreprise 7 accueille un stage et doit être refusée ; les autres éléments sont libres.
        String attendu = url.equals("/entreprises/7") ? "erreur" : "succes";
        mvc.perform(post(url + "/supprimer")).andExpect(flash().attributeExists(attendu));
    }

    @Test
    void laDateDeFinDoitSuivreLaDateDeDebut() throws Exception {
        mvc.perform(post("/stages/ajouter").param("titre", "Stage").param("etudiantId", "1").param("entrepriseId", "1")
                        .param("dateDebut", "2027-05-01").param("dateFin", "2027-02-01").param("description", "x")
                        .param("statut", "EN_ATTENTE"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("La date de fin doit être postérieure")));
    }

    @Test
    void unLienDangereuxEstRefuse() throws Exception {
        mvc.perform(post("/livrables/ajouter").param("titre", "Piège").param("stageId", "1")
                        .param("dateSoumission", "2026-10-01").param("url", "javascript:alert(1)")
                        .param("statut", "SOUMIS"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "url"));
    }

    @Test
    void lAffectationMetAJourLeStage() throws Exception {
        mvc.perform(post("/affectations/ajouter").param("etudiantId", "7").param("enseignantId", "6")
                        .param("stageId", "7").param("dateAffectation", "2026-12-01"))
                .andExpect(redirectedUrl("/affectations"));
        mvc.perform(get("/stages/7")).andExpect(content().string(containsString("Tarek Ellouze")));
        mvc.perform(post("/affectations/ajouter").param("etudiantId", "1").param("enseignantId", "6")
                        .param("stageId", "7").param("dateAffectation", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("appartient pas à l&#39;étudiant")));
    }

    @Test
    void leSuiviEnregistreAvancementEtEtape() throws Exception {
        mvc.perform(post("/stages/1/suivi").param("progression", "80").param("commentaire", "Tests terminés"))
                .andExpect(redirectedUrl("/stages/1/suivi"));
        mvc.perform(post("/stages/1/suivi/etapes/3/valider")).andExpect(flash().attributeExists("succes"));
        mvc.perform(get("/stages/1/suivi"))
                .andExpect(content().string(containsString("Tests terminés")))
                .andExpect(content().string(containsString("3 sur 4 validées")));
        mvc.perform(post("/stages/1/suivi").param("progression", "180").param("commentaire", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("La valeur maximale est 100 %.")));
        mvc.perform(post("/stages/3/suivi/etapes/9/valider")).andExpect(flash().attributeExists("erreur"));
    }

    @Test
    void lesStatutsSeChangentDepuisLesListes() throws Exception {
        mvc.perform(post("/livrables/2/statut").param("statut", "VALIDE")).andExpect(flash().attributeExists("succes"));
        mvc.perform(post("/observations/2/statut").param("statut", "APPLIQUEE"))
                .andExpect(flash().attributeExists("succes"));
        mvc.perform(post("/observations/1/statut").param("statut", "APPLIQUEE"))
                .andExpect(flash().attributeExists("erreur"));
    }
}
