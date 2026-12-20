package quoridor.model.observer;

/**
 * MVC : notifications envoyées par le modèle (Partie) à la vue et au contrôleur.
 * Le modèle ne connaît que cette interface, il n'importe aucune classe Swing.
 */
public interface QuoridorObserver {

    void partieCommencee(int taille, int nbJoueurs);

    void pionDeplace(int idJoueur, int depart, int destination);

    void murPose(int ligne, int colonne, boolean horizontal);

    void joueurActifChange(int idJoueur);

    void partieTerminee(String vainqueur);
}
