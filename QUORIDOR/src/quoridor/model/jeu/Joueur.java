package quoridor.model.jeu;

import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;

public abstract class Joueur {

    private final int m_id;
    private Sommet m_position;
    private int m_nbMurs;
    private final int m_nbMursInitial;
    private int m_nbDeplacements;
    private final ArrayList<Sommet> m_sommets_de_victoire;   // cases du bord opposé au départ

    protected Joueur(int id, Sommet position, ArrayList<Sommet> sommetsVictoire, int nbMurs) {
        m_id = id;
        m_position = position;
        m_nbMurs = nbMurs;
        m_nbMursInitial = nbMurs;
        m_nbDeplacements = 0;
        m_sommets_de_victoire = sommetsVictoire;
    }

    public int getId()           { return m_id; }
    public Sommet getPosition()  { return m_position; }
    public int getNbMurs()       { return m_nbMurs; }
    public int getNbMursPoses()  { return m_nbMursInitial - m_nbMurs; }
    public int getNbDeplacements() { return m_nbDeplacements; }
    public List<Sommet> getSommetsVictoire() { return m_sommets_de_victoire; }

    /** Déplacement possible seulement s'il existe une arête (donc pas de mur) vers la case voisine. */
    public boolean peutAller(Graphe g, Sommet destination) {
        return g.existeArete(m_position, destination);
    }

    /** Déplace le pion vers une case déjà validée par Partie (voisine directe ou saut). */
    public void irA(Sommet destination) {
        m_position = destination;
        m_nbDeplacements++;
    }

    public boolean peutPoserMur() {
        return m_nbMurs > 0;
    }

    /** À appeler quand Plateau.poserMur a accepté le mur. */
    public void consommerMur() {
        if (m_nbMurs <= 0) throw new IllegalStateException("Plus de murs pour " + getNom());
        m_nbMurs--;
    }

    public abstract String getNom();

    /** @return true si le joueur est sur une de ses cases de victoire. */
    public boolean aGagne() {
        for (Sommet s : m_sommets_de_victoire) {
            if (s.equals(m_position)) return true;
        }
        return false;
    }
}
