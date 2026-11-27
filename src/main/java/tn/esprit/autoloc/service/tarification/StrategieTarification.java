package tn.esprit.autoloc.service.tarification;

/**
 * Abstraction commune a toutes les politiques tarifaires (GoF Strategy).
 * Chaque implementation ne contient que sa formule.
 */
public interface StrategieTarification {

    /**
     * Code public de la politique, expose par l'API (ex. LONGUE_DUREE).
     * Chaque implementation connait son propre code : le contexte n'a pas a
     * dependre du nom du bean Spring, qui peut changer (conventions de nommage).
     */
    String code();

    double calculer(double tarifJournalier, int jours);
}
