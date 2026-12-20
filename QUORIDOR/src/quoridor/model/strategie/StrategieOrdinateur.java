package quoridor.model.strategie;

import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;

/** Façon de jouer de l'ordinateur (patron Stratégie) : une classe par niveau. */
public interface StrategieOrdinateur {

    /** Joue un coup pour joueur, via partie.deplacerPion ou partie.poserMur. */
    void jouer(Partie partie, Joueur joueur);
}
