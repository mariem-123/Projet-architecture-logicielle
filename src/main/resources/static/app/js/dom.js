// Construction de la page. Les textes passent toujours par textContent : aucune donnée n'est lue comme du HTML.

export function h(balise, attributs = {}, ...enfants) {
    const element = document.createElement(balise);
    for (const [nom, valeur] of Object.entries(attributs)) {
        if (valeur === false || valeur == null) continue;
        if (nom.startsWith('on')) element.addEventListener(nom.slice(2), valeur);
        else if (valeur === true) element.setAttribute(nom, '');
        else element.setAttribute(nom, valeur);
    }
    element.append(...enfants.flat().filter((e) => e != null && e !== false));
    return element;
}

export const icone = (nom) => h('i', { class: `bi ${nom}`, 'aria-hidden': 'true' });

export const bouton = (libelle, nomIcone, classe, action, attributs = {}) =>
    h('button', { type: 'button', class: `btn ${classe}`, onclick: action, ...attributs },
        nomIcone && icone(nomIcone), ' ', libelle);

export const badge = (statut) => (statut
    ? h('span', { class: `badge-statut badge-${statut.couleur}` }, icone(statut.icone), h('span', {}, statut.libelle))
    : h('span', { class: 'badge-statut badge-neutre' }, 'Sans stage'));

export const avancement = (valeur) => h('div', { class: 'avancement' },
    h('div', { class: 'progress', role: 'progressbar', 'aria-label': 'Avancement', 'aria-valuemin': 0,
        'aria-valuemax': 100, 'aria-valuenow': valeur },
    h('div', { class: 'progress-bar', style: `width: ${valeur}%` })),
    h('span', {}, `${valeur} %`));

export const carte = (titre, ...contenu) =>
    h('section', { class: 'carte' }, h('h2', { class: 'carte-titre' }, titre), ...contenu);

export const entete = (titre, sousTitre, retour, ...actions) => h('div', { class: 'entete-page' },
    h('div', {},
        retour && h('a', { class: 'lien-retour', href: retour }, icone('bi-arrow-left'), ' Retour'),
        h('h1', {}, titre), sousTitre && h('p', {}, sousTitre)),
    h('div', { class: 'entete-actions' }, ...actions));

/** Seuls les liens http(s) deviennent cliquables. */
export const lienExterne = (url, texte = 'Ouvrir le lien') => (/^https?:\/\//i.test(url || '')
    ? h('a', { href: url, target: '_blank', rel: 'noopener noreferrer nofollow' },
        icone('bi-box-arrow-up-right'), ' ', texte)
    : null);

const FORMAT_DATE = new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium' });
const FORMAT_DATE_HEURE = new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeStyle: 'short' });
export const date = (iso) => (iso ? FORMAT_DATE.format(new Date(`${iso}T00:00`)) : 'Non renseignée');
export const dateHeure = (iso) => FORMAT_DATE_HEURE.format(new Date(iso));

const messages = h('div', { class: 'zone-messages', role: 'status' });
document.body.append(messages);
export function annoncer(texte, type = 'success') {
    const alerte = h('div', { class: `alert alert-${type}` }, texte);
    messages.append(alerte);
    setTimeout(() => alerte.remove(), type === 'danger' ? 8000 : 4000);
}

/** Fenêtre de confirmation ; la promesse vaut true si l'utilisateur confirme. */
export function confirmer(titre, texte, libelle = 'Supprimer') {
    return new Promise((repondre) => {
        let reponse = false;
        const fenetre = h('div', { class: 'modal fade', tabindex: '-1', 'aria-label': titre },
            h('div', { class: 'modal-dialog modal-dialog-centered' }, h('div', { class: 'modal-content' },
                h('div', { class: 'modal-header' }, h('h2', { class: 'modal-title' }, titre)),
                h('div', { class: 'modal-body' }, texte),
                h('div', { class: 'modal-footer' },
                    h('button', { type: 'button', class: 'btn btn-outline-secondary', 'data-bs-dismiss': 'modal' }, 'Annuler'),
                    h('button', { type: 'button', class: 'btn btn-danger', 'data-bs-dismiss': 'modal',
                        onclick: () => { reponse = true; } }, libelle)))));
        document.body.append(fenetre);
        const modale = new bootstrap.Modal(fenetre);
        fenetre.addEventListener('hidden.bs.modal', () => { modale.dispose(); fenetre.remove(); repondre(reponse); });
        modale.show();
    });
}
