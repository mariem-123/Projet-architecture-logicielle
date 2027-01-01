package tn.iit.gestionstages.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.net.URI;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import tn.iit.gestionstages.config.DonneesDemonstration;
import tn.iit.gestionstages.entity.Utilisateur;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.security.ComptesUtilisateurs;
import tn.iit.gestionstages.service.CompteService;

/** Base des tests d'intégration : la vraie base H2 est recréée avec les données de démonstration avant chaque test. */
@SpringBootTest
@ActiveProfiles("test")
public abstract class TestIntegration {

    public static final String ADMIN = "admin@example.com";
    /** Encadre les stages 1 et 4. */
    public static final String ENSEIGNANTE = "sonia.belhadj@enseignant.example.com";
    /** Étudiante numéro 1, stage 1. */
    public static final String ETUDIANTE = "yasmine.trabelsi@etudiant.example.com";

    private static final Pattern LIEN = Pattern.compile("(?:href|src)=\"(/[^\"]*)\"");

    @Autowired
    private WebApplicationContext contexte;

    @Autowired
    private Flyway flyway;

    @Autowired
    private DonneesDemonstration donnees;

    @Autowired
    private CompteService initialisationComptes;

    @Autowired
    private UtilisateurRepository utilisateurs;

    @Value("${app.admin.email}")
    private String emailAdministrateur;

    @Value("${app.admin.mot-de-passe}")
    private String motDePasseAdministrateur;

    @Autowired
    protected ComptesUtilisateurs comptes;

    @BeforeEach
    void reinitialiserLaBase() {
        flyway.clean();
        flyway.migrate();
        donnees.run(null);
        initialisationComptes.initialiserAdministrateur(emailAdministrateur, motDePasseAdministrateur);
        Utilisateur admin = utilisateurs.findByEmailIgnoreCase(emailAdministrateur).orElseThrow();
        admin.setMotDePasseProvisoire(false);
        utilisateurs.save(admin);
    }

    /** Navigateur simulé, connecté avec ce compte et muni d'un jeton CSRF valide. */
    protected MockMvc connecte(String email) {
        return MockMvcBuilders.webAppContextSetup(contexte)
                .apply(springSecurity())
                .defaultRequest(get("/").with(user(comptes.loadUserByUsername(email))).with(csrf()))
                .build();
    }

    /** Suit chaque lien interne à partir du tableau de bord ; toutes les adresses doivent répondre 200. */
    protected static Set<String> parcourirLesLiens(MockMvc mvc) throws Exception {
        Set<String> vus = new HashSet<>(Set.of("/dashboard"));
        Deque<String> aVisiter = new ArrayDeque<>(vus);
        while (!aVisiter.isEmpty()) {
            String url = aVisiter.pop();
            MockHttpServletResponse reponse = mvc.perform(get(URI.create(url))).andReturn().getResponse();
            assertThat(reponse.getStatus()).as(url).isEqualTo(200);
            String type = reponse.getContentType();
            if (type == null || !type.startsWith("text/html")) {
                continue;
            }
            Matcher lien = LIEN.matcher(reponse.getContentAsString());
            while (lien.find()) {
                String cible = lien.group(1).replace("&amp;", "&");
                if (vus.add(cible)) {
                    aVisiter.push(cible);
                }
            }
        }
        return vus;
    }

    /** Navigateur simulé sans connexion ni jeton CSRF. */
    protected MockMvc anonyme() {
        return MockMvcBuilders.webAppContextSetup(contexte).apply(springSecurity()).build();
    }
}
