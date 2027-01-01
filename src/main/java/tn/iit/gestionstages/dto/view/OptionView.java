package tn.iit.gestionstages.dto.view;

/** Choix d'une liste déroulante. {@code parentId} sert à filtrer les stages selon l'étudiant. */
public record OptionView(
        Long id,
        String libelle,
        Long parentId) {
}
