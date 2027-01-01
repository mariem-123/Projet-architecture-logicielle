// Comportements communs à l'interface. Bootstrap gère les menus et les fenêtres.
(function () {
    'use strict';

    // 1. Fenêtre de confirmation : reprend l'adresse et le nom portés par le bouton cliqué.
    const suppression = document.getElementById('confirmationSuppression');
    if (suppression) {
        const role = (nom) => suppression.querySelector('[data-role="' + nom + '"]');
        suppression.addEventListener('show.bs.modal', (evenement) => {
            const donnees = evenement.relatedTarget.dataset;
            suppression.querySelector('form').action = donnees.url;
            role('nom').textContent = donnees.nom;
            role('titre').textContent = donnees.titre || 'Confirmer la suppression';
            role('texte').textContent = donnees.texte || 'Cette suppression est définitive.';
            role('bouton').textContent = donnees.bouton || 'Supprimer';
        });
    }

    // 2. Affectation : ne propose que les stages de l'étudiant, puis demande une confirmation.
    const affectation = document.getElementById('formulaireAffectation');
    if (affectation) {
        const etudiant = affectation.elements.etudiantId;
        const stage = affectation.elements.stageId;

        const filtrerStages = () => {
            Array.from(stage.options).forEach((option) => {
                const visible = !option.value || !etudiant.value || option.dataset.parent === etudiant.value;
                option.hidden = !visible;
                option.disabled = !visible;
            });
            if (stage.selectedOptions[0] && stage.selectedOptions[0].disabled) {
                stage.value = '';
            }
        };
        etudiant.addEventListener('change', filtrerStages);
        stage.addEventListener('change', () => {
            if (stage.value && !etudiant.value) {
                etudiant.value = stage.selectedOptions[0].dataset.parent;
                filtrerStages();
            }
        });
        filtrerStages();

        const fenetre = document.getElementById('confirmationAffectation');
        affectation.addEventListener('submit', (evenement) => {
            if (evenement.submitter && evenement.submitter.dataset.role === 'confirmer') {
                return;
            }
            evenement.preventDefault();
            fenetre.querySelectorAll('[data-recap]').forEach((zone) => {
                const champ = affectation.elements[zone.dataset.recap];
                zone.textContent = champ.type === 'date'
                    ? champ.value.split('-').reverse().join('/')
                    : champ.selectedOptions[0].textContent;
            });
            bootstrap.Modal.getOrCreateInstance(fenetre).show();
        });
    }

    // 3. Curseur d'avancement : affiche la valeur choisie.
    document.querySelectorAll('[data-curseur]').forEach((sortie) => {
        const curseur = document.getElementById(sortie.dataset.curseur);
        curseur.addEventListener('input', () => {
            sortie.textContent = curseur.value + ' %';
        });
    });
})();
