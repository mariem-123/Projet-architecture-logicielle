package tn.iit.gestionstages.controller.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import tn.iit.gestionstages.entity.Utilisateur;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.support.TestIntegration;

class ComptesRestTest extends TestIntegration {

    @Autowired
    private UtilisateurRepository comptes;

    @Autowired
    private EtudiantRepository etudiants;

    @Test
    void unAdministrateurPeutRechercherLesComptesSansExposerLesEmpreintes() throws Exception {
        connecte(ADMIN).perform(get("/api/comptes").param("q", "sonia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.contenu", hasSize(1)))
                .andExpect(jsonPath("$.contenu[0].role").value("ENSEIGNANT"))
                .andExpect(jsonPath("$.contenu[0].compteExistant").value(true))
                .andExpect(jsonPath("$.contenu[0].motDePasse").doesNotExist());
    }

    @Test
    void creationEtActivationViaApiRestentReserveesAuxAdministrateurs() throws Exception {
        String student = "{\"prenom\":\"Api\",\"nom\":\"Sans compte\","
                + "\"email\":\"api.sans.compte@example.com\",\"telephone\":\"20 123 456\","
                + "\"numeroEtudiant\":\"IIT-2026-903\",\"specialite\":\"Génie logiciel\","
                + "\"niveau\":\"Master 1\"}";
        connecte(ADMIN).perform(post("/api/etudiants").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(student))
                .andExpect(status().isCreated());
        Long etudiantId = etudiants.findAll().stream()
                .filter(e -> e.getEmail().equals("api.sans.compte@example.com"))
                .map(e -> e.getId()).findFirst().orElseThrow();

        connecte(ADMIN).perform(post("/api/comptes/etudiants/{id}/mot-de-passe", etudiantId).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.motDePasseProvisoire").isNotEmpty());

        Utilisateur enseignant = comptes.findByEmailIgnoreCase(ENSEIGNANTE).orElseThrow();
        connecte(ADMIN).perform(patch("/api/comptes/enseignants/{id}/activation",
                        enseignant.getEnseignant().getId())
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"actif\":false}"))
                .andExpect(status().isNoContent());
        assertThat(comptes.findById(enseignant.getId()).orElseThrow().isActif()).isFalse();

        anonyme().perform(get("/api/comptes")).andExpect(status().isUnauthorized());
        connecte(ETUDIANTE).perform(get("/api/comptes")).andExpect(status().isForbidden());
        connecte(ENSEIGNANTE).perform(post("/api/comptes/etudiants/1/mot-de-passe").with(csrf()))
                .andExpect(status().isForbidden());
        connecte(ETUDIANTE).perform(patch("/api/comptes/enseignants/1/activation").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"actif\":false}"))
                .andExpect(status().isForbidden());
    }
}
