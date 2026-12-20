package quoridor.model.jeu;

import quoridor.model.strategie.StrategieOrdinateur;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;

/** Joueur qui délègue le choix de son coup à une StrategieOrdinateur (patron Stratégie). */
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

    @Override
    public String getNom() {
        return m_nom;
    }

    @Override
    public boolean estOrdinateur() {
        return true;
    }

    public StrategieOrdinateur getStrategie() {
        return m_strategie;
    }

    public void jouer(Partie partie) {
        m_strategie.jouer(partie, this);
    }
}
