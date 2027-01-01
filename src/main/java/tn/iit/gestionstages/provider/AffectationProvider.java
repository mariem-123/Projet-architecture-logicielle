package tn.iit.gestionstages.provider;

import tn.iit.gestionstages.dto.form.AffectationForm;

/**
 * Affectation d'un encadrant. La liste des affectations se lit dans les stages :
 * un stage affecté possède un {@code enseignantId} et une {@code dateAffectation}.
 */
public interface AffectationProvider {

    void affecter(AffectationForm form);

    void retirer(Long stageId);
}
