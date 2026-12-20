package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.ArrayList;

/** Joueur qui choisit lui-même son coup en déléguant à une StrategieOrdinateur (patron Stratégie). */
public class JoueurOrdinateur extends Joueur {

    private String m_nom;
    private StrategieOrdinateur m_strategie;

    public JoueurOrdinateur(int id, String nom, Sommet position, ArrayList<Sommet> victoire, int nbMurs,
                            StrategieOrdinateur strategie) {
        super(id, position, victoire, nbMurs);
        m_strategie = strategie;
        m_nom = nom;
    }

    /** @return le nom du joueur */
    @Override
    public String getNom() {
        return m_nom;
    }

    /** @return true : c'est un ordinateur */
    public boolean estOrdinateur() {
        return true;
    }

    /** Joue son tour en déléguant à sa stratégie. */
    public void jouer(Partie partie) {
        m_strategie.jouer(partie, this);
    }
}
