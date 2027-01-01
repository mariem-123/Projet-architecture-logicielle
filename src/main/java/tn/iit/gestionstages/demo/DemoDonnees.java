package tn.iit.gestionstages.demo;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import tn.iit.gestionstages.demo.DemoDatabase.Avancement;
import tn.iit.gestionstages.demo.DemoDatabase.Etape;
import tn.iit.gestionstages.dto.form.EnseignantForm;
import tn.iit.gestionstages.dto.form.EntrepriseForm;
import tn.iit.gestionstages.dto.form.EtudiantForm;
import tn.iit.gestionstages.dto.form.LivrableForm;
import tn.iit.gestionstages.dto.form.ObservationForm;
import tn.iit.gestionstages.dto.form.ReunionForm;
import tn.iit.gestionstages.dto.form.StageForm;
import tn.iit.gestionstages.dto.type.StatutEtape;
import tn.iit.gestionstages.dto.type.StatutLivrable;
import tn.iit.gestionstages.dto.type.StatutRecommandation;
import tn.iit.gestionstages.dto.type.StatutReunion;
import tn.iit.gestionstages.dto.type.StatutStage;
import tn.iit.gestionstages.dto.type.TypeObservation;

/**
 * TEMPORAIRE : jeu de données fictif. Personnes, entreprises et coordonnées sont inventées.
 * Les dates sont calculées à partir d'aujourd'hui, pour que la démonstration reste cohérente.
 */
final class DemoDonnees {

    private static final LocalDate AUJOURDHUI = LocalDate.now();

    private DemoDonnees() {
    }

    static void remplir(DemoDatabase base) {
        etudiants(base);
        enseignants(base);
        entreprises(base);
        stages(base);
        suivi(base);
        reunions(base);
        observations(base);
        livrables(base);
    }

    private static void etudiants(DemoDatabase b) {
        etudiant(b, "Yasmine", "Trabelsi", "+216 20 100 101", "IIT-2024-001", "Génie logiciel", "Ingénieur 3");
        etudiant(b, "Ahmed", "Ben Salah", "+216 20 100 102", "IIT-2024-002", "Science des données", "Ingénieur 3");
        etudiant(b, "Ines", "Gharbi", "+216 20 100 103", "IIT-2024-003", "Réseaux et sécurité", "Master 2");
        etudiant(b, "Oussama", "Jlassi", "+216 20 100 104", "IIT-2024-004", "Génie logiciel", "Ingénieur 3");
        etudiant(b, "Nour", "Hamdi", "+216 20 100 105", "IIT-2024-005", "Informatique industrielle", "Ingénieur 2");
        etudiant(b, "Rayen", "Mejri", "+216 20 100 106", "IIT-2024-006", "Science des données", "Master 2");
        etudiant(b, "Salma", "Bouazizi", "+216 20 100 107", "IIT-2024-007", "Génie logiciel", "Licence 3");
        etudiant(b, "Khalil", "Ayari", "+216 20 100 108", "IIT-2024-008", "Réseaux et sécurité", "Ingénieur 3");
        etudiant(b, "Eya", "Chebbi", "+216 20 100 109", "IIT-2024-009", "Génie logiciel", "Ingénieur 2");
        etudiant(b, "Aziz", "Mansouri", "+216 20 100 110", "IIT-2024-010", "Science des données", "Ingénieur 3");
        etudiant(b, "Mariem", "Zouari", "+216 20 100 111", "IIT-2024-011", "Informatique industrielle", "Licence 3");
        etudiant(b, "Skander", "Dridi", "+216 20 100 112", "IIT-2024-012", "Réseaux et sécurité", "Master 1");
        etudiant(b, "Lina", "Karoui", "+216 20 100 113", "IIT-2024-013", "Génie logiciel", "Master 1");
        etudiant(b, "Youssef", "Sassi", "+216 20 100 114", "IIT-2024-014", "Science des données", "Ingénieur 2");
    }

    private static void enseignants(DemoDatabase b) {
        enseignant(b, "Sonia", "Belhadj", "+216 71 200 201", "Architecture logicielle", "Informatique");
        enseignant(b, "Karim", "Louati", "+216 71 200 202", "Intelligence artificielle", "Informatique");
        enseignant(b, "Hela", "Mrad", "+216 71 200 203", "Sécurité des réseaux", "Télécommunications");
        enseignant(b, "Walid", "Fakhfakh", "+216 71 200 204", "Systèmes embarqués", "Génie électrique");
        enseignant(b, "Amel", "Kchaou", "+216 71 200 205", "Bases de données", "Informatique");
        enseignant(b, "Tarek", "Ellouze", "+216 71 200 206", "Gestion de projet", "Management");
    }

    private static void entreprises(DemoDatabase b) {
        entreprise(b, "Numerys Conseil", "Services numériques", "12 rue des Jasmins", "Tunis", "Leila Ferchichi");
        entreprise(b, "DataVista", "Analyse de données", "45 avenue du Lac", "Tunis", "Mehdi Riahi");
        entreprise(b, "SecurNet Tunisie", "Cybersécurité", "8 rue de l'Innovation", "Ariana", "Rim Haddad");
        entreprise(b, "Medina Soft", "Édition de logiciels", "27 route de Gremda", "Sfax", "Hatem Jarraya");
        entreprise(b, "AutoTech Industrie", "Industrie automobile", "Zone industrielle, lot 14", "Sousse", "Nadia Khelifi");
        entreprise(b, "GreenWatt Énergie", "Énergies renouvelables", "3 boulevard de l'Environnement", "Nabeul", "Sami Toumi");
        entreprise(b, "CliniSoft Santé", "Santé numérique", "19 rue Ibn Sina", "Monastir", "Olfa Gabsi");
    }

    /** Colonnes : titre, étudiant, entreprise, enseignant, début et fin (en jours par rapport à aujourd'hui). */
    private static void stages(DemoDatabase b) {
        stage(b, "Plateforme de gestion des rendez-vous", 1L, 7L, 1L, -75, 45, StatutStage.EN_COURS,
                "Conception et développement d'une application web de prise de rendez-vous médicaux avec Spring Boot.");
        stage(b, "Prévision de la demande client", 2L, 2L, 2L, -60, 60, StatutStage.EN_COURS,
                "Construction de modèles de prévision à partir de l'historique des ventes et restitution dans un tableau de bord.");
        stage(b, "Audit de sécurité d'un réseau d'entreprise", 3L, 3L, 3L, -200, -20, StatutStage.TERMINE,
                "Analyse des vulnérabilités, tests autorisés et rédaction d'un plan de remédiation.");
        stage(b, "Refonte d'un portail collaboratif", 4L, 1L, 1L, -30, 90, StatutStage.EN_COURS,
                "Refonte de l'interface et de l'architecture d'un portail interne utilisé par les équipes projet.");
        stage(b, "Supervision d'une chaîne de production", 5L, 5L, 4L, -90, 15, StatutStage.EN_COURS,
                "Collecte des mesures de capteurs industriels et affichage en temps réel de l'état des machines.");
        stage(b, "Détection d'anomalies énergétiques", 6L, 6L, 2L, -210, -30, StatutStage.TERMINE,
                "Détection automatique des consommations anormales sur un parc de panneaux solaires.");
        stage(b, "Application mobile de suivi de commandes", 7L, 4L, null, 15, 105, StatutStage.EN_ATTENTE,
                "Développement d'une application mobile permettant aux clients de suivre leurs commandes.");
        stage(b, "Mise en place d'un centre de supervision", 8L, 3L, 3L, -45, 75, StatutStage.EN_COURS,
                "Déploiement d'outils de supervision et définition des procédures de réponse aux incidents.");
        stage(b, "Automatisation des tests logiciels", 9L, 4L, null, 20, 110, StatutStage.EN_ATTENTE,
                "Mise en place d'une chaîne d'intégration continue et de tests automatisés.");
        stage(b, "Segmentation de la clientèle", 10L, 2L, 5L, -50, 40, StatutStage.ANNULE,
                "Étude des profils clients. Stage annulé à la demande de l'entreprise.");
        stage(b, "Gestion électronique des documents", 13L, 1L, 5L, 10, 100, StatutStage.EN_ATTENTE,
                "Numérisation, classement et recherche des documents administratifs.");
    }

    private static void suivi(DemoDatabase b) {
        avancement(b, 1L, -60, 15, "Cahier des charges rédigé et validé avec l'entreprise.");
        avancement(b, 1L, -35, 40, "Modèle de données et maquettes terminés.");
        avancement(b, 1L, -6, 65, "Module de prise de rendez-vous fonctionnel, tests en cours.");
        avancement(b, 2L, -40, 20, "Données nettoyées et explorées.");
        avancement(b, 2L, -9, 45, "Premier modèle de prévision évalué.");
        avancement(b, 3L, -120, 50, "Cartographie du réseau et analyse terminées.");
        avancement(b, 3L, -25, 100, "Rapport d'audit remis et présenté.");
        avancement(b, 4L, -12, 20, "Audit de l'existant et priorités définis.");
        avancement(b, 5L, -55, 35, "Collecte des mesures opérationnelle.");
        avancement(b, 5L, -3, 80, "Tableau de supervision installé dans l'atelier.");
        avancement(b, 6L, -40, 100, "Solution livrée et documentation remise.");
        avancement(b, 8L, -15, 30, "Outil de supervision installé sur l'environnement de test.");

        validerEtapes(b, 1L, 2);
        validerEtapes(b, 2L, 1);
        validerEtapes(b, 3L, 4);
        validerEtapes(b, 5L, 3);
        validerEtapes(b, 6L, 4);
        validerEtapes(b, 8L, 1);
    }

    private static void reunions(DemoDatabase b) {
        reunion(b, 1L, "Lancement du stage", -70, 10, "Salle B12", StatutReunion.REALISEE,
                "Objectifs présentés. Prochaine étape : cahier des charges.");
        reunion(b, 1L, "Bilan de mi-parcours", -14, 14, "Visioconférence", StatutReunion.REALISEE,
                "Bon avancement. Renforcer la couverture des tests avant la livraison.");
        reunion(b, 2L, "Validation du jeu de données", -30, 9, "Bureau A204", StatutReunion.REALISEE,
                "Jeu de données validé. Documenter les règles de nettoyage.");
        reunion(b, 5L, "Visite de l'atelier", -5, 11, "AutoTech Industrie, Sousse", StatutReunion.REALISEE,
                "Démonstration convaincante sur la chaîne pilote.");
        reunion(b, 4L, "Revue de l'architecture", 3, 10, "Salle B12", StatutReunion.PLANIFIEE, null);
        reunion(b, 2L, "Présentation du modèle", 6, 15, "Visioconférence", StatutReunion.PLANIFIEE, null);
        reunion(b, 8L, "Point d'avancement mensuel", 9, 9, "Bureau C110", StatutReunion.PLANIFIEE, null);
        reunion(b, 10L, "Point de cadrage", -40, 16, "Salle B08", StatutReunion.ANNULEE,
                "Réunion annulée par l'entreprise.");
    }

    private static void observations(DemoDatabase b) {
        observation(b, TypeObservation.OBSERVATION, 1L, 1L, -14,
                "Travail sérieux et régulier. Les livraisons respectent le planning.", null);
        observation(b, TypeObservation.RECOMMANDATION, 1L, 1L, -13,
                "Ajouter des tests d'intégration sur le module de prise de rendez-vous.", StatutRecommandation.EN_COURS);
        observation(b, TypeObservation.RECOMMANDATION, 2L, 2L, -8,
                "Comparer le modèle retenu à une méthode de référence simple.", StatutRecommandation.A_TRAITER);
        observation(b, TypeObservation.OBSERVATION, 5L, 4L, -5,
                "Très bonne intégration dans l'équipe de l'entreprise.", null);
        observation(b, TypeObservation.RECOMMANDATION, 3L, 3L, -60,
                "Classer les vulnérabilités par niveau de gravité dans le rapport.", StatutRecommandation.APPLIQUEE);
        observation(b, TypeObservation.RECOMMANDATION, 4L, 1L, -10,
                "Présenter deux scénarios d'architecture avant de choisir.", StatutRecommandation.A_TRAITER);
        observation(b, TypeObservation.OBSERVATION, 8L, 3L, -7,
                "Bonne maîtrise des outils. La documentation doit être plus régulière.", null);
    }

    private static void livrables(DemoDatabase b) {
        livrable(b, "Cahier des charges", 1L, -58, "cahier-des-charges.pdf", null, StatutLivrable.VALIDE,
                "Besoins fonctionnels et techniques de la plateforme.");
        livrable(b, "Prototype de l'application", 1L, -7, null, "https://example.com/prototype-rendez-vous",
                StatutLivrable.SOUMIS, "Version de démonstration en ligne.");
        livrable(b, "Rapport d'exploration des données", 2L, -28, "exploration-donnees.pdf", null,
                StatutLivrable.A_CORRIGER, "Préciser le traitement des valeurs manquantes.");
        livrable(b, "Rapport d'audit final", 3L, -26, "rapport-audit.pdf", "https://example.com/rapport-audit",
                StatutLivrable.VALIDE, "Synthèse des vulnérabilités et plan de remédiation.");
        livrable(b, "Schéma de l'architecture", 4L, -11, "architecture-portail.png", null, StatutLivrable.SOUMIS,
                "Vue d'ensemble de l'architecture proposée.");
        livrable(b, "Guide d'utilisation du tableau", 5L, -2, null, "https://example.com/guide-supervision",
                StatutLivrable.SOUMIS, "Guide destiné aux opérateurs de l'atelier.");
        livrable(b, "Mémoire de fin d'études", 6L, -38, "memoire.pdf", null, StatutLivrable.VALIDE,
                "Version finale du mémoire.");
    }

    // --- Petites méthodes de création ---

    private static void etudiant(DemoDatabase b, String prenom, String nom, String telephone, String numero,
                                 String specialite, String niveau) {
        EtudiantForm f = new EtudiantForm();
        f.setPrenom(prenom);
        f.setNom(nom);
        f.setEmail(email(prenom, nom, "etudiant.example.com"));
        f.setTelephone(telephone);
        f.setNumeroEtudiant(numero);
        f.setSpecialite(specialite);
        f.setNiveau(niveau);
        b.etudiants.ajouter(f);
    }

    private static void enseignant(DemoDatabase b, String prenom, String nom, String telephone,
                                   String specialite, String departement) {
        EnseignantForm f = new EnseignantForm();
        f.setPrenom(prenom);
        f.setNom(nom);
        f.setEmail(email(prenom, nom, "enseignant.example.com"));
        f.setTelephone(telephone);
        f.setSpecialite(specialite);
        f.setDepartement(departement);
        b.enseignants.ajouter(f);
    }

    private static void entreprise(DemoDatabase b, String nom, String secteur, String adresse, String ville,
                                   String responsable) {
        EntrepriseForm f = new EntrepriseForm();
        f.setNom(nom);
        f.setSecteur(secteur);
        f.setAdresse(adresse);
        f.setVille(ville);
        f.setEmail("contact@" + sansAccent(nom.split(" ")[0]) + ".example.com");
        f.setTelephone("+216 70 300 30" + (b.entreprises.flux().count() + 1));
        f.setSiteWeb("https://example.com");
        f.setResponsable(responsable);
        b.entreprises.ajouter(f);
    }

    private static void stage(DemoDatabase b, String titre, Long etudiant, Long entreprise, Long enseignant,
                              int debut, int fin, StatutStage statut, String description) {
        StageForm f = new StageForm();
        f.setTitre(titre);
        f.setEtudiantId(etudiant);
        f.setEntrepriseId(entreprise);
        f.setEnseignantId(enseignant);
        f.setDateDebut(AUJOURDHUI.plusDays(debut));
        f.setDateFin(AUJOURDHUI.plusDays(fin));
        f.setStatut(statut);
        f.setDescription(description);
        Long id = b.ajouterStage(f);
        if (enseignant != null) {
            b.datesAffectation.put(id, AUJOURDHUI.plusDays(Math.min(debut - 7, -1)));
        }
    }

    private static void avancement(DemoDatabase b, Long stage, int jour, int progression, String commentaire) {
        b.avancements.ajouter(new Avancement(stage, AUJOURDHUI.plusDays(jour), progression, commentaire,
                b.nomEtudiant(b.stages.get(stage).getEtudiantId())));
    }

    /** Valide les premières étapes du stage et place la suivante « en cours ». */
    private static void validerEtapes(DemoDatabase b, Long stage, int nombre) {
        List<Long> ids = b.etapes.flux().filter(e -> e.getValue().stageId().equals(stage))
                .map(e -> e.getKey()).toList();
        for (int i = 0; i < ids.size() && i <= nombre; i++) {
            Etape e = b.etapes.get(ids.get(i));
            b.etapes.remplacer(ids.get(i), new Etape(stage, e.titre(), e.description(), e.datePrevue(),
                    i < nombre ? StatutEtape.VALIDEE : StatutEtape.EN_COURS));
        }
    }

    private static void reunion(DemoDatabase b, Long stage, String sujet, int jour, int heure, String lieu,
                                StatutReunion statut, String notes) {
        ReunionForm f = new ReunionForm();
        f.setStageId(stage);
        f.setSujet(sujet);
        f.setDateHeure(AUJOURDHUI.plusDays(jour).atTime(LocalTime.of(heure, 0)));
        f.setLieu(lieu);
        f.setStatut(statut);
        f.setNotes(notes);
        b.reunions.ajouter(f);
    }

    private static void observation(DemoDatabase b, TypeObservation type, Long etudiant, Long enseignant, int jour,
                                    String description, StatutRecommandation statut) {
        ObservationForm f = new ObservationForm();
        f.setType(type);
        f.setEtudiantId(etudiant);
        f.setEnseignantId(enseignant);
        f.setDate(AUJOURDHUI.plusDays(jour));
        f.setDescription(description);
        f.setStatutRecommandation(statut);
        b.observations.ajouter(f);
    }

    private static void livrable(DemoDatabase b, String titre, Long stage, int jour, String fichier, String url,
                                 StatutLivrable statut, String description) {
        LivrableForm f = new LivrableForm();
        f.setTitre(titre);
        f.setStageId(stage);
        f.setDateSoumission(AUJOURDHUI.plusDays(jour));
        f.setNomFichier(fichier);
        f.setUrl(url);
        f.setStatut(statut);
        f.setDescription(description);
        b.livrables.ajouter(f);
    }

    private static String email(String prenom, String nom, String domaine) {
        return sansAccent(prenom) + "." + sansAccent(nom) + "@" + domaine;
    }

    private static String sansAccent(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("[^A-Za-z]", "").toLowerCase();
    }
}
