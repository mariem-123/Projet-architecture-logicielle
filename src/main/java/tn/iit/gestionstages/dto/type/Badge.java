package tn.iit.gestionstages.dto.type;

/** Valeur affichable sous forme de badge coloré dans les pages Thymeleaf. */
public interface Badge {

    /** Texte français affiché à l'utilisateur. */
    String getLibelle();

    /** Couleur du badge : suffixe d'une classe CSS « badge-* » de style.css. */
    String getCouleur();

    /** Icône Bootstrap Icons : le statut ne repose jamais sur la couleur seule. */
    String getIcone();
}
