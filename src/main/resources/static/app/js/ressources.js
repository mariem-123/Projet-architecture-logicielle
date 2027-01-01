// Description de chaque ressource : colonnes, filtres, champs et droits. Les vues génériques s'en servent.
// Les droits servent à masquer les boutons inutiles ; le serveur les vérifie toujours.
import { avancement, badge, date, dateHeure, lienExterne } from './dom.js';

export const etat = { moi: null, ref: null };

export const statut = (famille, valeur) => etat.ref.statuts[famille].find((s) => s.valeur === valeur);
const estAdmin = () => etat.moi.role === 'ADMIN';
const estEnseignant = () => etat.moi.role === 'ENSEIGNANT';
const estEtudiant = () => etat.moi.role === 'ETUDIANT';
const pasEtudiant = () => !estEtudiant();
export const role = { estAdmin, estEnseignant, estEtudiant };

const optionsStatut = (famille) => () => etat.ref.statuts[famille].map((s) => [s.valeur, s.libelle]);
const optionsTexte = (cle) => () => etat.ref[cle].map((v) => [v, v]);
const nom = (p) => `${p.prenom} ${p.nom}`;
const texte = (nomChamp, libelle, options = {}) => ({ nom: nomChamp, libelle, type: 'text', requis: true, ...options });
const personne = [texte('prenom', 'Prénom'), texte('nom', 'Nom'), texte('email', 'E-mail', { type: 'email' }),
    texte('telephone', 'Téléphone', { type: 'tel', aide: 'Exemple : +216 20 123 456' })];
const reference = (nomChamp, libelle, ressource, etiquette, requis = true) =>
    ({ nom: nomChamp, libelle, type: 'reference', ressource, etiquette, requis });
const stageDe = reference('stageId', 'Stage concerné', 'stages', (s) => `${s.titre} – ${s.etudiantNom}`);
const observationAMoi = (o) => estAdmin() || o.enseignantId === etat.moi.enseignantId;

export const ressources = {
    etudiants: {
        titre: 'Étudiants', singulier: 'l’étudiant', ajout: 'Ajouter un étudiant', icone: 'bi-mortarboard',
        visible: pasEtudiant, creer: estAdmin, modifier: estAdmin, details: true, nom,
        recherche: 'Nom, e-mail ou numéro',
        filtres: [['specialite', 'Spécialité', optionsTexte('specialites')], ['niveau', 'Niveau', optionsTexte('niveaux')],
            ['statut', 'Stage', optionsStatut('stage')]],
        colonnes: [['Étudiant', nom, (e) => e.email], ['Numéro', (e) => e.numeroEtudiant],
            ['Spécialité', (e) => e.specialite], ['Niveau', (e) => e.niveau],
            ['Stage', (e) => badge(statut('stage', e.statutStage))]],
        champs: [...personne, texte('numeroEtudiant', 'Numéro étudiant'),
            texte('specialite', 'Spécialité', { type: 'liste', options: optionsTexte('specialites') }),
            texte('niveau', 'Niveau', { type: 'liste', options: optionsTexte('niveaux') })],
    },
    enseignants: {
        titre: 'Enseignants', singulier: 'l’enseignant', ajout: 'Ajouter un enseignant', icone: 'bi-person-video3',
        visible: estAdmin, creer: estAdmin, modifier: estAdmin, details: true, nom,
        recherche: 'Nom, e-mail ou spécialité',
        filtres: [['departement', 'Département', optionsTexte('departements')]],
        colonnes: [['Enseignant', nom, (e) => e.email], ['Spécialité', (e) => e.specialite],
            ['Département', (e) => e.departement], ['Téléphone', (e) => e.telephone]],
        champs: [...personne, texte('specialite', 'Spécialité'),
            texte('departement', 'Département', { type: 'liste', options: optionsTexte('departements') })],
    },
    entreprises: {
        titre: 'Entreprises', singulier: 'l’entreprise', ajout: 'Ajouter une entreprise', icone: 'bi-buildings',
        visible: pasEtudiant, creer: estAdmin, modifier: estAdmin, details: true, nom: (e) => e.nom,
        recherche: 'Nom, secteur ou responsable', filtres: [],
        colonnes: [['Entreprise', (e) => e.nom, (e) => e.secteur], ['Ville', (e) => e.ville],
            ['Responsable', (e) => e.responsable], ['Contact', (e) => e.telephone, (e) => e.email]],
        champs: [texte('nom', 'Nom'), texte('secteur', 'Secteur d’activité'), texte('adresse', 'Adresse'),
            texte('ville', 'Ville'), texte('email', 'E-mail', { type: 'email' }), texte('telephone', 'Téléphone', { type: 'tel' }),
            texte('siteWeb', 'Site web', { type: 'url', requis: false, aide: 'Commence par http:// ou https://' }),
            texte('responsable', 'Responsable du stagiaire')],
    },
    stages: {
        titre: 'Stages', singulier: 'le stage', ajout: 'Ajouter un stage', icone: 'bi-briefcase',
        visible: () => true, creer: estAdmin, modifier: estAdmin, details: true, nom: (s) => s.titre,
        recherche: 'Titre, étudiant, entreprise ou encadrant', filtres: [['statut', 'Statut', optionsStatut('stage')]],
        colonnes: [['Stage', (s) => s.titre, (s) => s.entrepriseNom], ['Étudiant', (s) => s.etudiantNom],
            ['Encadrant', (s) => s.enseignantNom || 'Non affecté'], ['Avancement', (s) => avancement(s.progression)],
            ['Statut', (s) => badge(statut('stage', s.statut))]],
        champs: [texte('titre', 'Titre du stage'),
            reference('etudiantId', 'Étudiant', 'etudiants', (e) => `${nom(e)} (${e.numeroEtudiant})`),
            reference('entrepriseId', 'Entreprise d’accueil', 'entreprises', (e) => `${e.nom} – ${e.ville}`),
            reference('enseignantId', 'Enseignant encadrant', 'enseignants', (e) => `${nom(e)} – ${e.specialite}`, false),
            texte('statut', 'Statut', { type: 'liste', options: optionsStatut('stage'), defaut: 'EN_ATTENTE' }),
            texte('dateDebut', 'Date de début', { type: 'date' }),
            texte('dateFin', 'Date de fin', { type: 'date', erreurLiee: 'periodeValide' }),
            texte('description', 'Description', { type: 'zone' })],
    },
    reunions: {
        titre: 'Réunions', singulier: 'la réunion', ajout: 'Planifier une réunion', icone: 'bi-calendar-event',
        visible: () => true, creer: pasEtudiant, modifier: pasEtudiant, details: true, nom: (r) => r.sujet,
        recherche: 'Sujet, étudiant, encadrant ou lieu', filtres: [['statut', 'Statut', optionsStatut('reunion')]],
        colonnes: [['Réunion', (r) => r.sujet, (r) => r.etudiantNom], ['Date', (r) => dateHeure(r.dateHeure)],
            ['Lieu', (r) => r.lieu], ['Statut', (r) => badge(statut('reunion', r.statut))]],
        champs: [stageDe, texte('sujet', 'Sujet'), texte('dateHeure', 'Date et heure', { type: 'datetime-local' }),
            texte('lieu', 'Lieu'), texte('statut', 'Statut', { type: 'liste', options: optionsStatut('reunion'), defaut: 'PLANIFIEE' }),
            texte('notes', 'Notes', { type: 'zone', requis: false })],
    },
    observations: {
        titre: 'Observations', singulier: 'l’observation', ajout: 'Ajouter une observation', icone: 'bi-chat-left-text',
        visible: () => true, creer: pasEtudiant, modifier: observationAMoi, nom: (o) => o.description,
        recherche: 'Étudiant, encadrant ou texte',
        filtres: [['type', 'Type', optionsStatut('typeObservation')], ['statut', 'Statut', optionsStatut('recommandation')]],
        colonnes: [['Description', (o) => o.description], ['Type', (o) => badge(statut('typeObservation', o.type))],
            ['Étudiant', (o) => o.etudiantNom], ['Encadrant', (o) => o.enseignantNom], ['Date', (o) => date(o.date)],
            ['Statut', (o) => (o.statutRecommandation ? badge(statut('recommandation', o.statutRecommandation)) : 'Sans suivi')]],
        champs: [texte('type', 'Type', { type: 'liste', options: optionsStatut('typeObservation'), defaut: 'OBSERVATION' }),
            texte('statutRecommandation', 'Statut de la recommandation', { type: 'liste', options: optionsStatut('recommandation'),
                requis: false, aide: 'À remplir pour une recommandation seulement.', erreurLiee: 'statutCoherent' }),
            reference('etudiantId', 'Étudiant concerné', 'etudiants', nom),
            reference('enseignantId', 'Enseignant encadrant', 'enseignants', nom),
            texte('date', 'Date', { type: 'date' }), texte('description', 'Description', { type: 'zone' })],
        statutRapide: { famille: 'recommandation', valeur: (o) => o.statutRecommandation,
            autorise: (o) => o.type === 'RECOMMANDATION' && observationAMoi(o) },
    },
    livrables: {
        titre: 'Livrables', singulier: 'le livrable', ajout: 'Déposer un livrable', icone: 'bi-folder2-open',
        visible: () => true, creer: () => !estEnseignant(), nom: (l) => l.titre,
        modifier: (l) => estAdmin() || (estEtudiant() && l.statut !== 'VALIDE'),
        recherche: 'Titre, étudiant, stage ou fichier', filtres: [['statut', 'Statut', optionsStatut('livrable')]],
        colonnes: [['Livrable', (l) => l.titre, (l) => l.description], ['Étudiant', (l) => l.etudiantNom, (l) => l.stageTitre],
            ['Fichier ou lien', (l) => lienExterne(l.url) || l.nomFichier, (l) => (l.url ? l.nomFichier : null)],
            ['Soumis le', (l) => date(l.dateSoumission)], ['Statut', (l) => badge(statut('livrable', l.statut))]],
        champs: [stageDe, texte('titre', 'Titre'),
            texte('nomFichier', 'Nom du fichier', { requis: false }),
            texte('url', 'Lien externe', { type: 'url', requis: false, erreurLiee: 'referencePresente',
                aide: 'Indiquez un nom de fichier, un lien ou les deux.' }),
            texte('dateSoumission', 'Date de soumission', { type: 'date' }),
            texte('statut', 'Statut', { type: 'liste', options: optionsStatut('livrable'), defaut: 'SOUMIS', visible: estAdmin }),
            texte('description', 'Description', { type: 'zone', requis: false })],
        statutRapide: { famille: 'livrable', valeur: (l) => l.statut, autorise: pasEtudiant },
    },
};
