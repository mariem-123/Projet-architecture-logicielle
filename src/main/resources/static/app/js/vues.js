// Les vues : chacune reçoit l'adresse demandée et renvoie les éléments à afficher.
import { api } from './api.js';
import { annoncer, avancement, badge, bouton, carte, confirmer, date, dateHeure, entete, h, icone, lienExterne } from './dom.js';
import { etat, ressources, role, statut } from './ressources.js';

const aller = (adresse) => { location.hash = adresse; };
const recharger = () => window.dispatchEvent(new HashChangeEvent('hashchange'));

/** Exécute une écriture, puis annonce le résultat. */
async function executer(action, succes) {
    try {
        await action();
        annoncer(succes);
        return true;
    } catch (erreur) {
        annoncer(erreur.message, 'danger');
        return false;
    }
}

// --- Liste ---
export async function liste(cle, parametres) {
    const r = ressources[cle];
    const page = await api.lire(cle, { ...parametres, taille: 8 });
    const adresse = (n) => `#/${cle}?${new URLSearchParams({ ...parametres, page: n })}`;
    const filtrer = (evenement) => {
        evenement.preventDefault();
        const choix = [...new FormData(evenement.target)].filter(([, v]) => v !== '');
        aller(`/${cle}?${new URLSearchParams(choix)}`);
    };
    return [
        entete(r.titre, null, null, r.creer() && h('a', { class: 'btn btn-primary', href: `#/${cle}/ajouter` },
            icone('bi-plus-lg'), ' ', r.ajout)),
        h('form', { class: 'carte filtres', onsubmit: filtrer },
            h('div', { class: 'filtre filtre-recherche' }, h('label', { class: 'form-label', for: 'q' }, 'Rechercher'),
                h('input', { class: 'form-control', type: 'search', id: 'q', name: 'q', value: parametres.q || '',
                    placeholder: r.recherche })),
            r.filtres.map(([nom, libelle, options]) => h('div', { class: 'filtre' },
                h('label', { class: 'form-label', for: nom }, libelle),
                selection({ id: nom, name: nom }, options(), parametres[nom], 'Tous'))),
            h('div', { class: 'filtre-boutons' },
                h('button', { class: 'btn btn-primary', type: 'submit' }, icone('bi-search'), ' Filtrer'),
                Object.keys(parametres).length > 0 && h('a', { class: 'btn btn-outline-secondary', href: `#/${cle}` }, 'Effacer'))),
        h('section', { class: 'carte carte-tableau' },
            page.contenu.length === 0
                ? h('div', { class: 'vide' }, icone(r.icone), h('p', {}, 'Aucun élément à afficher.'))
                : [tableau(cle, page.contenu), pagination(page, adresse)]),
    ];
}

function tableau(cle, lignes) {
    const r = ressources[cle];
    return h('table', { class: 'table tableau' },
        h('thead', {}, h('tr', {}, r.colonnes.map(([titre]) => h('th', { scope: 'col' }, titre)),
            h('th', { scope: 'col' }, h('span', { class: 'visually-hidden' }, 'Actions')))),
        h('tbody', {}, lignes.map((ligne) => h('tr', {},
            r.colonnes.map(([titre, valeur, detail], i) => h('td', { 'data-label': titre },
                i === 0 && r.details
                    ? h('a', { class: 'lien-fort', href: `#/${cle}/${ligne.id}` }, valeur(ligne))
                    : h('span', {}, valeur(ligne) ?? ''),
                detail && detail(ligne) && h('small', { class: 'sous-ligne' }, detail(ligne)))),
            h('td', { class: 'cellule-actions' }, h('div', { class: 'actions-ligne' }, actions(cle, ligne)))))));
}

function actions(cle, ligne) {
    const r = ressources[cle];
    const nom = r.nom(ligne);
    const rapide = r.statutRapide;
    return [
        rapide && rapide.autorise(ligne) && selection({ class: 'form-select form-select-sm', 'aria-label': `Changer le statut de ${nom}`,
            onchange: async (e) => {
                await executer(() => api.ajuster(`${cle}/${ligne.id}/statut`, { statut: e.target.value }), 'Statut mis à jour.');
                recharger();
            } }, etat.ref.statuts[rapide.famille].map((s) => [s.valeur, s.libelle]), rapide.valeur(ligne)),
        r.modifier(ligne) && h('a', { class: 'btn btn-icone', href: `#/${cle}/${ligne.id}/modifier`, title: 'Modifier',
            'aria-label': `Modifier ${nom}` }, icone('bi-pencil')),
        r.modifier(ligne) && h('button', { class: 'btn btn-icone btn-icone-danger', type: 'button', title: 'Supprimer',
            'aria-label': `Supprimer ${nom}`, onclick: () => supprimer(cle, ligne, recharger) }, icone('bi-trash')),
    ];
}

async function supprimer(cle, ligne, ensuite) {
    const r = ressources[cle];
    if (await confirmer('Confirmer la suppression', `${r.nom(ligne)} : cette suppression est définitive.`)
        && await executer(() => api.supprimer(`${cle}/${ligne.id}`), 'Suppression effectuée.')) {
        ensuite();
    }
}

function pagination(page, adresse) {
    const debut = (page.page - 1) * page.taille + 1;
    return h('div', { class: 'pagination-zone' },
        h('span', {}, `${debut} à ${debut + page.contenu.length - 1} sur ${page.totalElements}`),
        page.totalPages > 1 && h('nav', { 'aria-label': 'Pagination' }, h('ul', { class: 'pagination' },
            Array.from({ length: page.totalPages }, (_, i) => i + 1).map((n) =>
                h('li', { class: `page-item${n === page.page ? ' active' : ''}` },
                    h('a', { class: 'page-link', href: adresse(n), 'aria-current': n === page.page ? 'page' : null }, n))))));
}

function selection(attributs, options, valeur, vide) {
    return h('select', { class: 'form-select', ...attributs },
        vide !== undefined && h('option', { value: '' }, vide),
        options.map(([v, libelle]) => h('option', { value: v, selected: String(v) === String(valeur ?? '') }, libelle)));
}

// --- Formulaire ---
export async function formulaire(cle, id, parametres) {
    const r = ressources[cle];
    const element = id ? await api.lire(`${cle}/${id}`) : {};
    const champs = r.champs.filter((c) => !c.visible || c.visible());
    const listes = {};
    await Promise.all(champs.filter((c) => c.type === 'reference').map(async (c) => {
        listes[c.nom] = (await api.tout(c.ressource)).map((e) => [e.id, c.etiquette(e)]);
    }));
    const valeurDe = (c) => element[c.nom] ?? parametres[c.nom]
        ?? (c.nom === 'enseignantId' && role.estEnseignant() ? etat.moi.enseignantId : c.defaut) ?? '';

    const saisie = (c) => {
        const commun = { id: c.nom, name: c.nom, required: c.requis };
        if (c.type === 'reference' || c.type === 'liste') {
            return selection(commun, c.type === 'liste' ? c.options() : listes[c.nom], valeurDe(c),
                c.requis ? 'Sélectionner' : 'Non renseigné');
        }
        if (c.type === 'zone') return h('textarea', { class: 'form-control', rows: 5, ...commun }, valeurDe(c));
        const valeur = c.type === 'datetime-local' ? String(valeurDe(c)).slice(0, 16) : valeurDe(c);
        return h('input', { class: 'form-control', type: c.type, value: valeur, ...commun });
    };

    const envoyer = async (evenement) => {
        evenement.preventDefault();
        const formulaireSaisi = evenement.target;
        const bouton = formulaireSaisi.querySelector('[type=submit]');
        const donnees = Object.fromEntries([...new FormData(formulaireSaisi)].map(([k, v]) => [k, v.trim() === '' ? null : v.trim()]));
        afficherErreurs(formulaireSaisi, champs, {});
        bouton.disabled = true;
        try {
            await (id ? api.remplacer(`${cle}/${id}`, donnees) : api.creer(cle, donnees));
            annoncer(id ? 'Modification enregistrée.' : 'Ajout enregistré.');
            aller(id && r.details ? `/${cle}/${id}` : `/${cle}`);
        } catch (erreur) {
            afficherErreurs(formulaireSaisi, champs, erreur.erreurs);
            annoncer(erreur.message, 'danger');
        } finally {
            bouton.disabled = false;
        }
    };

    return [
        entete(id ? `Modifier ${r.singulier}` : r.ajout, 'Les champs marqués d’un astérisque sont obligatoires.', `#/${cle}`),
        h('form', { class: 'carte formulaire', onsubmit: envoyer },
            h('div', { class: 'row g-3' }, champs.map((c) => h('div', { class: c.type === 'zone' ? 'col-12' : 'col-md-6' },
                h('label', { class: 'form-label', for: c.nom }, c.libelle, c.requis && h('span', { class: 'requis' }, ' *')),
                saisie(c),
                h('div', { class: 'erreur-liee', 'data-erreur': c.nom, id: `${c.nom}-erreur` }),
                c.aide && h('p', { class: 'aide' }, c.aide)))),
            h('div', { class: 'formulaire-boutons' }, h('a', { class: 'btn btn-outline-secondary', href: `#/${cle}` }, 'Annuler'),
                h('button', { class: 'btn btn-primary', type: 'submit' }, icone('bi-check-lg'), ' Enregistrer'))),
    ];
}

function afficherErreurs(zone, champs, erreurs) {
    champs.forEach((c) => {
        const message = erreurs[c.nom] || erreurs[c.erreurLiee] || '';
        zone.querySelector(`[data-erreur="${c.nom}"]`).textContent = message;
        zone.elements[c.nom].classList.toggle('is-invalid', Boolean(message));
        zone.elements[c.nom].setAttribute('aria-describedby', `${c.nom}-erreur`);
    });
}

// --- Détails ---
export async function details(cle, id) {
    const r = ressources[cle];
    const element = await api.lire(`${cle}/${id}`);
    const lignes = r.champs.map((c) => {
        const valeur = element[c.nom];
        if (c.type === 'reference') return [c.libelle, element[c.nom.replace('Id', c.nom === 'stageId' ? 'Titre' : 'Nom')] || 'Non affecté'];
        if (c.type === 'date') return [c.libelle, date(valeur)];
        if (c.type === 'datetime-local') return [c.libelle, dateHeure(valeur)];
        if (c.type === 'url') return [c.libelle, lienExterne(valeur, valeur) || 'Non renseigné'];
        if (c.nom === 'statut') return [c.libelle, badge(statut(cle === 'stages' ? 'stage' : 'reunion', valeur))];
        return [c.libelle, valeur || 'Non renseigné'];
    });
    return [
        entete(r.nom(element), null, r.visible() ? `#/${cle}` : '#/',
            r.modifier(element) && bouton('Supprimer', 'bi-trash', 'btn-outline-danger', () => supprimer(cle, element, () => aller(`/${cle}`))),
            r.modifier(element) && h('a', { class: 'btn btn-primary', href: `#/${cle}/${id}/modifier` }, icone('bi-pencil'), ' Modifier')),
        carte('Informations', h('dl', { class: 'fiche' }, lignes.map(([titre, valeur]) =>
            h('div', {}, h('dt', {}, titre), h('dd', {}, valeur))))),
        cle === 'stages' && await suivi(element),
    ].flat().filter(Boolean);
}

async function suivi(stage) {
    const donnees = await api.lire(`stages/${stage.id}/suivi`);
    const enCours = stage.statut === 'EN_COURS';
    const validees = donnees.etapes.filter((e) => e.statut === 'VALIDEE').length;
    const agir = async (action, message) => { if (await executer(action, message)) recharger(); };
    const declarer = (evenement) => {
        evenement.preventDefault();
        const saisie = new FormData(evenement.target);
        agir(() => api.creer(`stages/${stage.id}/avancements`,
            { progression: Number(saisie.get('progression')), commentaire: saisie.get('commentaire').trim() }), 'Avancement enregistré.');
    };
    const sortie = h('output', { for: 'progression' }, `${stage.progression} %`);
    return [
        role.estAdmin() && await affectation(stage, agir),
        h('div', { class: 'grille-suivi' },
            h('div', {}, carte(['Étapes', h('small', {}, `${validees} sur ${donnees.etapes.length} validées`)],
                h('ol', { class: 'etapes' }, donnees.etapes.map((e) => {
                    const s = statut('etape', e.statut);
                    return h('li', { class: `etape-${s.couleur}` }, h('i', { class: `bi etape-icone ${s.icone}`, 'aria-hidden': 'true' }),
                        h('div', { class: 'etape-texte' }, h('strong', {}, e.titre), h('p', {}, e.description),
                            h('small', {}, `${s.libelle}, prévue le ${date(e.datePrevue)}`)),
                        enCours && e.statut === 'EN_COURS' && !role.estEtudiant() && bouton('Valider', null, 'btn-sm btn-primary',
                            () => agir(() => api.creer(`stages/${stage.id}/etapes/${e.id}/validation`), 'Étape validée.')));
                })))),
            h('div', {}, carte('Avancement', avancement(stage.progression),
                enCours && !role.estEnseignant() && h('form', { class: 'mt-3', onsubmit: declarer },
                    h('label', { class: 'form-label', for: 'progression' }, 'Nouvel avancement : ', sortie),
                    h('input', { class: 'form-range', type: 'range', id: 'progression', name: 'progression', min: 0, max: 100, step: 5,
                        value: stage.progression, oninput: (e) => { sortie.textContent = `${e.target.value} %`; } }),
                    h('label', { class: 'form-label', for: 'commentaire' }, 'Travail réalisé'),
                    h('textarea', { class: 'form-control', id: 'commentaire', name: 'commentaire', rows: 3, maxlength: 500, required: true }),
                    h('button', { class: 'btn btn-primary mt-3', type: 'submit' }, 'Enregistrer l’avancement')),
                h('ul', { class: 'liste-lignes mt-3' }, donnees.avancements.map((a) => h('li', {},
                    h('div', {}, h('span', {}, a.commentaire), h('small', { class: 'sous-ligne' }, `${a.auteur}, le ${date(a.date)}`)),
                    h('strong', { class: 'nombre' }, `${a.progression} %`))))))),
    ];
}

async function affectation(stage, agir) {
    const enseignants = await api.tout('enseignants');
    const aujourdhui = new Date().toLocaleDateString('sv-SE');
    const affecter = (evenement) => {
        evenement.preventDefault();
        const saisie = new FormData(evenement.target);
        agir(() => api.remplacer(`stages/${stage.id}/affectation`,
            { enseignantId: Number(saisie.get('enseignantId')), dateAffectation: saisie.get('dateAffectation') }), 'Encadrant affecté.');
    };
    return carte('Affectation de l’encadrant', h('form', { class: 'filtres', onsubmit: affecter },
        h('div', { class: 'filtre filtre-recherche' }, h('label', { class: 'form-label', for: 'enseignantId' }, 'Enseignant'),
            selection({ id: 'enseignantId', name: 'enseignantId', required: true },
                enseignants.map((e) => [e.id, `${e.prenom} ${e.nom}`]), stage.enseignantId, 'Sélectionner')),
        h('div', { class: 'filtre' }, h('label', { class: 'form-label', for: 'dateAffectation' }, 'Date'),
            h('input', { class: 'form-control', type: 'date', id: 'dateAffectation', name: 'dateAffectation', required: true,
                value: stage.dateAffectation || aujourdhui })),
        h('div', { class: 'filtre-boutons' }, h('button', { class: 'btn btn-primary', type: 'submit' }, 'Affecter'),
            stage.enseignantId && bouton('Retirer', null, 'btn-outline-secondary',
                () => agir(() => api.supprimer(`stages/${stage.id}/affectation`), 'Affectation retirée.')))));
}

// --- Tableau de bord ---
export async function tableauDeBord() {
    const t = await api.lire('tableau-de-bord');
    const chiffre = (nomIcone, valeur, libelle, adresse) => h('a', { class: 'indicateur', href: adresse }, icone(nomIcone),
        h('span', {}, h('strong', {}, valeur), ` ${libelle}`));
    return [
        entete(role.estAdmin() ? 'Tableau de bord' : `Bonjour ${etat.moi.nom}`, etat.moi.roleLibelle),
        h('section', { class: 'indicateurs', 'aria-label': 'Indicateurs' },
            !role.estEtudiant() && chiffre('bi-mortarboard', t.etudiants, 'Étudiants', '#/etudiants'),
            role.estAdmin() && chiffre('bi-person-video3', t.enseignants, 'Enseignants', '#/enseignants'),
            !role.estEtudiant() && chiffre('bi-buildings', t.entreprises, 'Entreprises', '#/entreprises'),
            chiffre('bi-briefcase', t.stages, 'Stages au total', '#/stages'),
            chiffre('bi-play-circle', t.stagesEnCours, 'Stages en cours', '#/stages?statut=EN_COURS'),
            chiffre('bi-check-circle', t.stagesTermines, 'Stages terminés', '#/stages?statut=TERMINE')),
        h('div', { class: 'grille-deux' },
            carte('Activité récente', h('ol', { class: 'chronologie' }, t.activites.map((e) => h('li', {},
                h('span', { class: 'chronologie-icone' }, icone(e.icone)),
                h('div', {}, h('a', { class: 'lien-fort', href: `#/stages/${e.stageId}` }, e.titre), h('p', {}, e.description),
                    h('time', { datetime: e.date }, date(e.date))))))),
            h('div', {}, carte('Stages par statut', h('ul', { class: 'repartition' }, t.repartition.map((p) => {
                const s = statut('stage', p.statut);
                return h('li', {}, h('a', { href: `#/stages?statut=${p.statut}` },
                    h('span', { class: 'repartition-nom' }, icone(s.icone), h('span', {}, s.libelle)),
                    h('span', { class: 'repartition-piste' }, h('span', { class: `barre-${s.couleur}`, style: `width: ${p.pourcentage}%` })),
                    h('span', { class: 'repartition-valeur' }, h('strong', {}, p.nombre), h('small', {}, `${p.pourcentage} %`))));
            }))), h('div', { class: 'mt-3' }, carte('Réunions récentes et à venir', h('ul', { class: 'liste-lignes' }, t.reunions.map((r) =>
                h('li', {}, h('div', {}, h('a', { class: 'lien-fort', href: `#/reunions/${r.id}` }, r.sujet),
                    h('small', { class: 'sous-ligne' }, `${r.etudiantNom}, ${dateHeure(r.dateHeure)}`)),
                badge(statut('reunion', r.statut))))))))),
    ];
}
