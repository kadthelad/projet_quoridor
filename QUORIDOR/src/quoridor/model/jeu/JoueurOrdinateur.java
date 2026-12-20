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
        if (strategie == null) throw new IllegalArgumentException("Un ordinateur a besoin d'une stratégie");
        m_strategie = strategie;
        m_nom = nom;
    }

    /** @return le nom du joueur */
    @Override
    public String getNom() {
        return m_nom;
    }

    /** @return true : c'est un ordinateur */
    @Override
    public boolean estOrdinateur() {
        return true;
    }

    public StrategieOrdinateur getStrategie() {
        return m_strategie;
    }

    /** Joue son tour en déléguant à sa stratégie. */
    public void jouer(Partie partie) {
        m_strategie.jouer(partie, this);
    }
}
