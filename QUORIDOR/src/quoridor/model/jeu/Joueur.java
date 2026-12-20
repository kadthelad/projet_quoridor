package quoridor.model.jeu;

import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;

/** État d'un joueur : position, cases de victoire, murs et nombre de déplacements. */
public abstract class Joueur {

    private final int m_id;
    private Sommet m_position;
    private int m_nbMurs;
    private final int m_nbMursInitial;
    private int m_nbDeplacements;
    private final ArrayList<Sommet> m_sommets_de_victoire;

    protected Joueur(int id, Sommet position, ArrayList<Sommet> sommetsVictoire, int nbMurs) {
        if (position == null) throw new IllegalArgumentException("Un joueur doit avoir une position de départ");
        if (nbMurs < 0) throw new IllegalArgumentException("Nombre de murs négatif : " + nbMurs);
        m_id = id;
        m_position = position;
        m_nbMurs = nbMurs;
        m_nbMursInitial = nbMurs;
        m_nbDeplacements = 0;
        m_sommets_de_victoire = (sommetsVictoire == null) ? new ArrayList<>() : sommetsVictoire;
    }

    public int getId()           { return m_id; }
    public Sommet getPosition()  { return m_position; }
    public int getNbMurs()       { return m_nbMurs; }
    public int getNbMursPoses()  { return m_nbMursInitial - m_nbMurs; }
    public int getNbDeplacements() { return m_nbDeplacements; }
    public List<Sommet> getSommetsVictoire() { return m_sommets_de_victoire; }

    /** Pas de mur entre les deux cases = il existe une arête. */
    public boolean peutAller(Graphe g, Sommet destination) {
        return g.existeArete(m_position, destination);
    }

    /** Déplace le pion (la destination a déjà été validée par Partie). */
    public void irA(Sommet destination) {
        if (destination == null) throw new IllegalArgumentException("Destination null");
        m_position = destination;
        m_nbDeplacements++;
    }

    /** Remet le pion sur une case sans compter de déplacement. */
    public void replacer(Sommet position) {
        if (position == null) throw new IllegalArgumentException("Position null");
        m_position = position;
    }

    public boolean peutPoserMur() {
        return m_nbMurs > 0;
    }

    public void consommerMur() {
        if (m_nbMurs <= 0) throw new IllegalStateException("Plus de murs pour " + getNom());
        m_nbMurs--;
    }

    public abstract String getNom();

    public abstract boolean estOrdinateur();

    public boolean aGagne() {
        return m_sommets_de_victoire.contains(m_position);
    }
}
