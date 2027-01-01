# API REST

La documentation interactive est à `/swagger-ui.html`, une fois connecté.

## Connexion

1. `GET /api/moi` : le serveur dépose un cookie `XSRF-TOKEN` (la réponse est 401 si l'on n'est pas connecté).
2. `POST /connexion` avec `email` et `motDePasse` (formulaire), `Accept: application/json` et l'en-tête `X-XSRF-TOKEN` : 204 ou 401.
3. Toute écriture renvoie la valeur du cookie dans `X-XSRF-TOKEN`.
4. `POST /deconnexion` ferme la session : 204.

## Ressources

`etudiants`, `enseignants`, `entreprises`, `stages`, `reunions`, `observations` et `livrables` ont les mêmes opérations :

| Méthode | Adresse | Réponse |
|---|---|---|
| GET | `/api/{ressource}` | 200, une page |
| GET | `/api/{ressource}/{id}` | 200 ou 404 |
| POST | `/api/{ressource}` | 201 et en-tête `Location` |
| PUT | `/api/{ressource}/{id}` | 200 |
| DELETE | `/api/{ressource}/{id}` | 204, ou 409 si la fiche est utilisée |

Paramètres des listes : `q` (recherche), `page` (à partir de 1), `taille` (100 au plus), et des filtres :

| Ressource | Filtres |
|---|---|
| `etudiants` | `specialite`, `niveau`, `statut` |
| `enseignants` | `departement` |
| `entreprises` | `ville` |
| `stages`, `reunions`, `livrables` | `statut` |
| `observations` | `type`, `statut` |

## Opérations particulières

| Méthode | Adresse | Effet |
|---|---|---|
| GET | `/api/comptes?q=...` | Comptes étudiants et enseignants et fiches sans compte, recherchés par nom ou e-mail (administrateur uniquement) |
| POST | `/api/comptes/etudiants/{id}/mot-de-passe` | Créer ou réinitialiser le compte ; renvoie une seule fois le mot de passe provisoire (administrateur uniquement) |
| POST | `/api/comptes/enseignants/{id}/mot-de-passe` | Créer ou réinitialiser le compte ; renvoie une seule fois le mot de passe provisoire (administrateur uniquement) |
| PATCH | `/api/comptes/etudiants/{id}/activation` | Activer ou désactiver avec `{"actif": true}` ou `{"actif": false}` (administrateur uniquement) |
| PATCH | `/api/comptes/enseignants/{id}/activation` | Activer ou désactiver avec `{"actif": true}` ou `{"actif": false}` (administrateur uniquement) |
| PUT | `/api/stages/{id}/affectation` | Affecter un encadrant |
| DELETE | `/api/stages/{id}/affectation` | Retirer l'encadrant |
| GET | `/api/stages/{id}/suivi` | Étapes, avancements, chronologie |
| POST | `/api/stages/{id}/avancements` | Déclarer un avancement |
| POST | `/api/stages/{id}/etapes/{etapeId}/validation` | Valider l'étape en cours |
| PATCH | `/api/livrables/{id}/statut` | Changer le statut |
| PATCH | `/api/observations/{id}/statut` | Changer le statut d'une recommandation |
| GET | `/api/tableau-de-bord` | Indicateurs et activité |
| GET | `/api/referentiels` | Listes de choix et libellés des statuts |
| GET | `/api/moi` | Utilisateur connecté |

L'adresse e-mail d'un compte reste synchronisée avec celle de sa fiche étudiante ou enseignante ; sa modification se fait avec le `PUT` correspondant sur `/api/etudiants/{id}` ou `/api/enseignants/{id}`. Les opérations sur les comptes exigent le rôle `ADMIN`.

## Formats

Une page de liste :

```json
{ "contenu": [], "page": 1, "taille": 10, "totalElements": 14, "totalPages": 2 }
```

Une erreur (format standard « Problem Details ») ; `erreurs` n'est présent que pour une saisie invalide :

```json
{ "status": 400, "detail": "Des champs ne sont pas valides.", "erreurs": { "email": "L'adresse e-mail est obligatoire." } }
```

| Code | Sens |
|---|---|
| 400 | Saisie ou paramètre invalide |
| 401 | Non connecté |
| 403 | Action interdite pour ce rôle, ou jeton CSRF absent |
| 404 | Introuvable ou hors de portée |
| 409 | Refus par une règle métier ou conflit |
