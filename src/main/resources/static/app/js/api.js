// Dialogue avec l'API REST. La session est dans un cookie ; le jeton CSRF est relu avant chaque écriture.

export class ErreurApi extends Error {
    constructor(statut, message, erreurs) {
        super(message);
        this.statut = statut;
        this.erreurs = erreurs || {};
    }
}

const RACINE = new URL('../', document.baseURI);

let surSessionPerdue = () => {};
export const quandSessionPerdue = (action) => { surSessionPerdue = action; };

function jetonCsrf() {
    const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='));
    return cookie ? decodeURIComponent(cookie.split('=')[1]) : null;
}

async function envoyer(chemin, options = {}) {
    const entetes = { Accept: 'application/json', ...options.headers };
    if (options.method && options.method !== 'GET') {
        if (!jetonCsrf()) {
            await fetch(new URL('api/moi', RACINE)); // le serveur dépose le jeton dans un cookie
        }
        entetes['X-XSRF-TOKEN'] = jetonCsrf();
    }
    let reponse;
    try {
        reponse = await fetch(new URL(chemin, RACINE), { ...options, headers: entetes });
    } catch {
        throw new ErreurApi(0, 'Le serveur ne répond pas. Vérifiez votre connexion.');
    }
    if (reponse.ok) {
        return reponse.status === 204 ? null : reponse.json().catch(() => null);
    }
    const detail = await reponse.json().catch(() => ({}));
    if (reponse.status === 401 && !options.sansRedirection) {
        surSessionPerdue();
    }
    throw new ErreurApi(reponse.status, detail.detail || 'Une erreur est survenue.', detail.erreurs);
}

const ecrire = (method) => (chemin, corps) => envoyer(`api/${chemin}`, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: corps === undefined ? undefined : JSON.stringify(corps),
});

export const api = {
    lire: (chemin, parametres = {}) => {
        const requete = new URLSearchParams(Object.entries(parametres).filter(([, v]) => v !== '' && v != null));
        return envoyer(`api/${chemin}${requete.size ? `?${requete}` : ''}`);
    },
    creer: ecrire('POST'),
    remplacer: ecrire('PUT'),
    ajuster: ecrire('PATCH'),
    supprimer: ecrire('DELETE'),
    moi: () => envoyer('api/moi', { sansRedirection: true }),
    connexion: (email, motDePasse) => envoyer('connexion', {
        method: 'POST', body: new URLSearchParams({ email, motDePasse }), sansRedirection: true,
    }),
    deconnexion: () => envoyer('deconnexion', { method: 'POST' }),
    /** Toutes les lignes visibles d'une ressource, pour les listes déroulantes. */
    async tout(ressource) {
        const premiere = await api.lire(ressource, { taille: 100 });
        const suite = await Promise.all(Array.from({ length: premiere.totalPages - 1 },
            (_, i) => api.lire(ressource, { taille: 100, page: i + 2 })));
        return [premiere, ...suite].flatMap((page) => page.contenu);
    },
};
