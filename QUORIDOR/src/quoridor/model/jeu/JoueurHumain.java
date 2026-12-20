package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.ArrayList;

/** Joueur dont les coups viennent des clics transmis par le contrôleur. */
public class JoueurHumain extends Joueur {

    private String m_nom;

    public JoueurHumain(int id, String nom, Sommet position, ArrayList<Sommet> victoire, int nbMurs) {
        super(id, position, victoire, nbMurs);
        m_nom = nom;
    }

    @Override
    public String getNom() {
        return m_nom;
    }

    @Override
    public boolean estOrdinateur() {
        return false;
    }
}
