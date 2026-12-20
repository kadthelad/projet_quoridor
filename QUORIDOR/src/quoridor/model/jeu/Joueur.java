package quoridor.model.jeu;

import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;

/** État d'un joueur : position, cases de victoire, murs restants et posés, nombre de déplacements. */
public abstract class Joueur {

    private final int m_id;
    private Sommet m_position;
    private int m_nbMurs;
    private final int m_nbMursInitial;
    private int m_nbDeplacements;
    private final ArrayList<Sommet> m_sommets_de_victoire;   // cases du bord opposé au départ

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

    /** Déplacement possible seulement s'il existe une arête (donc pas de mur) vers la case voisine. */
    public boolean peutAller(Graphe g, Sommet destination) {
        return g.existeArete(m_position, destination);
    }

    /** Déplace le pion vers une case déjà validée par Partie (voisine directe ou saut). */
    public void irA(Sommet destination) {
        if (destination == null) throw new IllegalArgumentException("Destination null");
        m_position = destination;
        m_nbDeplacements++;
    }

    /** Remet le pion sur une case sans compter de déplacement (réinitialisation du plateau en Pac-Man). */
    public void replacer(Sommet position) {
        if (position == null) throw new IllegalArgumentException("Position null");
        m_position = position;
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

    /** @return true si ce joueur est joué par l'ordinateur. */
    public abstract boolean estOrdinateur();

    /** @return true si le joueur est sur une de ses cases de victoire. */
    public boolean aGagne() {
        for (Sommet s : m_sommets_de_victoire) {
            if (s.equals(m_position)) return true;
        }
        return false;
    }
}
