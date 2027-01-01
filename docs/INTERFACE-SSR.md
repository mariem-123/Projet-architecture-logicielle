# Interface SSR (Étudiant 1)

Pages Thymeleaf et contrôleurs Spring MVC. Aucune entité JPA, aucun repository, aucun contrôleur REST.

## Lancer et tester

Il faut Java 17 ou plus récent.

| Action | Windows | Linux et macOS |
|---|---|---|
| Lancer | `mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |
| Tester | `mvnw.cmd test` | `./mvnw test` |

Ouvrir ensuite <http://localhost:8080>. Les données reviennent à leur état de départ à chaque redémarrage.

## Où se trouve quoi

| Paquetage ou dossier | Rôle |
|---|---|
| `controller/web` | Un contrôleur MVC par rubrique |
| `controller/web/support` | Recherche, listes déroulantes, chronologie, messages |
| `dto/form` | Champs saisis et règles de validation |
| `dto/view` | Données affichées par les pages |
| `dto/type` | Statuts affichés (libellé, couleur, icône) |
| `provider` | Interfaces : ce que les pages attendent des services |
| `demo` | **Temporaire** : données fictives en mémoire |
| `templates/fragments` | Menu, barre du haut, pagination, champs de formulaire |

Parcours d'une requête : navigateur → contrôleur → `provider` → (`demo` aujourd'hui, services demain) → page Thymeleaf.

Les contrôleurs ont un nom de bean explicite (`etudiantWebController`, etc.) et leur propre paquetage. Ils peuvent donc
coexister avec des contrôleurs REST qui porteraient le même nom de classe.

## Brancher les vrais services

Pour chaque interface de `provider`, écrire une petite classe qui appelle le service et convertit ses objets :

```java
@Component
@Primary // prioritaire sur la version de démonstration
public class EnseignantServiceProvider implements EnseignantProvider {

    private final EnseignantService service; // service écrit par l'Étudiant 3

    public EnseignantServiceProvider(EnseignantService service) {
        this.service = service;
    }

    @Override
    public List<EnseignantView> lister() {
        return service.findAll().stream().map(this::versVue).toList();
    }

    // trouver, creer, modifier et supprimer suivent le même principe
}
```

Les noms `EnseignantService` et `findAll` sont des exemples : utiliser ceux du vrai service.

1. Écrire les neuf classes : étudiants, enseignants, entreprises, stages, affectations, suivi, réunions, observations, livrables.
2. Les brancher ensemble, car les données de démonstration se référencent entre elles.
3. Supprimer le paquetage `demo`, puis retirer `@Primary`.
4. Adapter `InterfaceWebTest`, qui s'appuie sur les données de démonstration.

Pour refuser une opération, lancer `OperationImpossibleException` avec un message en français : la page l'affiche.

## Points à décider en équipe

- `dto/type` contient des statuts d'affichage. Si l'Étudiant 3 crée ses propres énumérations, les convertir dans les adaptateurs.
- Le statut de stage d'un étudiant est calculé à partir de ses stages. Il n'est donc pas saisi dans le formulaire.
- Un livrable garde un nom de fichier ou un lien, pas le fichier lui-même.
- Les listes sont filtrées et paginées en mémoire. C'est suffisant pour un petit volume.
- La déconnexion est visuelle. Avec Spring Security, `DeconnexionController` sera à remplacer. Les formulaires utilisent
  `th:action`, qui ajoute automatiquement le jeton CSRF.
