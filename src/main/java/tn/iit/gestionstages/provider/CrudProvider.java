package tn.iit.gestionstages.provider;

import java.util.List;
import java.util.Optional;

/**
 * Contrat minimal dont les contrôleurs MVC ont besoin pour afficher et modifier des données.
 *
 * <p>Ce n'est pas une couche métier : aucune règle ici. Aujourd'hui, le paquetage {@code demo}
 * fournit des données temporaires. Demain, une petite classe d'adaptation appellera les services
 * de l'équipe, sans modifier ni les contrôleurs ni les pages.</p>
 *
 * <p>Les méthodes d'écriture peuvent lever {@link OperationImpossibleException} ; son message
 * est affiché tel quel à l'utilisateur.</p>
 *
 * @param <V> objet affiché (paquetage dto.view)
 * @param <F> formulaire saisi (paquetage dto.form)
 */
public interface CrudProvider<V, F> {

    List<V> lister();

    Optional<V> trouver(Long id);

    V creer(F form);

    V modifier(Long id, F form);

    void supprimer(Long id);
}
