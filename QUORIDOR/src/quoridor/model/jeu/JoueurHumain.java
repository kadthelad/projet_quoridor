package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.ArrayList;

/** Joueur dont les actions viennent des clics de la vue. */
public class JoueurHumain extends Joueur {

    private String m_nom;

    public JoueurHumain(int id, String nom, Sommet position, ArrayList<Sommet> victoire, int nbMurs) {
        super(id, position, victoire, nbMurs);
        m_nom = nom;
    }


    /** @return le nom du joueur */
    @Override
    public String getNom() {
        return m_nom;
    }

    /** @return false : un humain n'est pas un ordinateur */
    @Override
    public boolean estOrdinateur() {
        return false;
    }
}
