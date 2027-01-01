// Point d'entrée de l'interface CSR : connexion, menu et choix de la vue selon l'adresse (#/etudiants, #/stages/1...).
import { api, quandSessionPerdue } from './api.js';
import { annoncer, h, icone } from './dom.js';
import { etat, ressources } from './ressources.js';
import { details, formulaire, liste, tableauDeBord } from './vues.js';

const racine = document.getElementById('racine');
let numeroAffichage = 0;

function connexion() {
    etat.moi = null;
    const erreur = h('div', { class: 'erreur-liee', role: 'alert' });
    const envoyer = async (evenement) => {
        evenement.preventDefault();
        const saisie = new FormData(evenement.target);
        erreur.textContent = '';
        try {
            await api.connexion(saisie.get('email'), saisie.get('motDePasse'));
            await demarrer();
        } catch (e) {
            erreur.textContent = e.message;
        }
    };
    racine.replaceChildren(h('div', { class: 'page-seule' }, h('main', { class: 'carte page-connexion' },
        h('h1', {}, 'Gestion des stages'), h('p', {}, 'Interface dynamique (CSR)'),
        h('form', { onsubmit: envoyer },
            h('label', { class: 'form-label', for: 'email' }, 'E-mail'),
            h('input', { class: 'form-control', type: 'email', id: 'email', name: 'email', autocomplete: 'username', required: true }),
            h('label', { class: 'form-label mt-3', for: 'motDePasse' }, 'Mot de passe'),
            h('input', { class: 'form-control', type: 'password', id: 'motDePasse', name: 'motDePasse',
                autocomplete: 'current-password', required: true }),
            erreur,
            h('button', { class: 'btn btn-primary w-100 mt-4', type: 'submit' }, 'Se connecter')))));
}

function gabarit() {
    const lien = (adresse, nomIcone, libelle) => h('a', { class: 'menu-lien', href: `#/${adresse}`, 'data-rubrique': adresse },
        icone(nomIcone), h('span', {}, libelle));
    const quitter = async () => {
        await api.deconnexion().catch(() => {});
        connexion();
    };
    racine.replaceChildren(h('div', { class: 'application' },
        h('aside', { class: 'menu-lateral offcanvas-lg offcanvas-start', tabindex: '-1', id: 'menuLateral', 'aria-label': 'Menu principal' },
            h('div', { class: 'menu-marque' }, h('a', { href: '#/' },
                h('img', { src: '../images/logo.svg', alt: '', width: 36, height: 36 }), h('span', {}, 'Gestion des stages')),
            h('button', { type: 'button', class: 'btn-close btn-close-white d-lg-none', 'data-bs-dismiss': 'offcanvas',
                'data-bs-target': '#menuLateral', 'aria-label': 'Fermer le menu' })),
            h('nav', { class: 'menu-liens', 'aria-label': 'Rubriques' }, lien('', 'bi-speedometer2', 'Tableau de bord'),
                Object.entries(ressources).filter(([, r]) => r.visible()).map(([cle, r]) => lien(cle, r.icone, r.titre))),
            h('div', { class: 'menu-profil' }, h('span', { class: 'pastille pastille-claire', 'aria-hidden': 'true' }, icone('bi-person')),
                h('span', { class: 'menu-profil-texte' }, h('strong', {}, etat.moi.nom), h('small', {}, etat.moi.roleLibelle)),
                h('button', { class: 'btn-icone-claire', type: 'button', title: 'Se déconnecter', 'aria-label': 'Se déconnecter',
                    onclick: quitter }, icone('bi-box-arrow-right')))),
        h('div', { class: 'zone-principale' },
            h('header', { class: 'barre-haut' },
                h('button', { class: 'btn btn-icone d-lg-none', type: 'button', 'data-bs-toggle': 'offcanvas',
                    'data-bs-target': '#menuLateral', 'aria-label': 'Ouvrir le menu' }, icone('bi-list')),
                h('span', { class: 'text-secondary' }, 'Interface dynamique (CSR)'),
                h('a', { class: 'ms-auto', href: '../dashboard' }, 'Interface classique (SSR)')),
            h('main', { class: 'contenu', id: 'contenu' }))));
}

async function afficher() {
    if (!etat.moi) return;
    const numero = ++numeroAffichage;
    const [chemin, requete] = location.hash.replace(/^#\/?/, '').split('?');
    const [cle, id, action] = chemin.split('/');
    const parametres = Object.fromEntries(new URLSearchParams(requete));
    const zone = document.getElementById('contenu');
    document.querySelectorAll('[data-rubrique]').forEach((l) => {
        l.classList.toggle('actif', l.dataset.rubrique === cle);
        l.toggleAttribute('aria-current', l.dataset.rubrique === cle);
    });
    const menu = bootstrap.Offcanvas.getInstance(document.getElementById('menuLateral'));
    if (menu) menu.hide();
    zone.setAttribute('aria-busy', 'true');
    let vue;
    try {
        if (!cle) vue = await tableauDeBord();
        else if (!ressources[cle]) vue = [message('Page introuvable', 'Cette page n’existe pas.')];
        else if (id === 'ajouter') vue = await formulaire(cle, null, parametres);
        else if (action === 'modifier') vue = await formulaire(cle, id, parametres);
        else if (id) vue = await details(cle, id);
        else vue = await liste(cle, parametres);
    } catch (erreur) {
        if (erreur.statut === undefined) console.error(erreur);
        vue = [message(erreur.statut === 404 ? 'Élément introuvable' : 'Affichage impossible', erreur.message)];
    }
    // Une réponse lente ne remplace pas une page demandée après elle.
    if (numero === numeroAffichage && etat.moi) {
        zone.removeAttribute('aria-busy');
        zone.replaceChildren(...vue.filter(Boolean));
        window.scrollTo(0, 0);
    }
}

const message = (titre, texte) => h('section', { class: 'page-message' }, h('h1', {}, titre), h('p', {}, texte),
    h('a', { class: 'btn btn-primary', href: '#/' }, 'Revenir au tableau de bord'));

async function demarrer() {
    etat.moi = await api.moi();
    if (etat.moi.motDePasseProvisoire) {
        location.href = '../mon-compte/mot-de-passe';
        return;
    }
    etat.ref = await api.lire('referentiels');
    gabarit();
    await afficher();
}

quandSessionPerdue(() => {
    if (etat.moi) {
        connexion();
        annoncer('Votre session est terminée. Reconnectez-vous.', 'warning');
    }
});
window.addEventListener('hashchange', afficher);
demarrer().catch(connexion);
