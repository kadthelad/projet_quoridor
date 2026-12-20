package quoridor.model.jeu;

import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.function.Predicate;

public class Plateau {

    private final Parametres m_parametres;
    private final Graphe m_graphe;
    private final int m_taille;
    // murs[l][c] : un mur ancré à l'intersection des cases (l,c), (l,c+1), (l+1,c), (l+1,c+1)
    private final boolean[][] m_murHorizontal;
    private final boolean[][] m_murVretical;

    public Plateau(Parametres parametres) {
        this.m_parametres = parametres;
        this.m_taille = parametres.getTaillePlateau();
        this.m_graphe = Graphe.creerGrille(m_taille);
        this.m_murHorizontal = new boolean[m_taille - 1][m_taille - 1];
        this.m_murVretical = new boolean[m_taille - 1][m_taille - 1];
    }

    public Graphe getM_graphe() { return m_graphe; }

    public int getTaille() { return m_taille; }

    public Sommet sommet(int ligne, int colonne) {
        return new Sommet(ligne * m_taille + colonne);
    }

    public int ligne(Sommet s) { return s.getId() / m_taille; }

    public int colonne(Sommet s) { return s.getId() % m_taille; }

    /** Sommet décalé de (dl, dc) par rapport à s, ou null si hors plateau. */
    public Sommet sommetRelatif(Sommet s, int dl, int dc) {
        int l = ligne(s) + dl;
        int c = colonne(s) + dc;
        if (l < 0 || c < 0 || l >= m_taille || c >= m_taille) return null;
        return sommet(l, c);
    }

    /** @return true si un mur (horizontal ou vertical) est ancré en (l, c). */
    public boolean murPresent(int l, int c) {
        if (l < 0 || c < 0 || l >= m_taille - 1 || c >= m_taille - 1) return false;
        return m_murHorizontal[l][c] || m_murVretical[l][c];
    }

    public boolean murHorizontalPresent(int l, int c) {
        return l >= 0 && c >= 0 && l < m_taille - 1 && c < m_taille - 1 && m_murHorizontal[l][c];
    }

    public boolean murVerticalPresent(int l, int c) {
        return l >= 0 && c >= 0 && l < m_taille - 1 && c < m_taille - 1 && m_murVretical[l][c];
    }

    /**
     * Pose un mur de longueur 2 ancré en (ligne, colonne).
     * - Horizontal : bloque le passage entre les lignes l et l+1, sur les colonnes c et c+1
     * - Vertical : bloque le passage entre les colonnes c et c+1, sur les lignes l et l+1
     * "valide" sert à vérifier les règles du jeu une fois le mur posé
     * (par exemple : chaque joueur a encore un chemin vers son objectif).
     * Si le mur est refusé, le graphe est remis dans son état d'origine.
     */
    public boolean poserMur(int l, int c, boolean horizontal, Predicate<Graphe> valide) {
        if (l < 0 || c < 0 || l >= m_taille - 1 || c >= m_taille - 1) return false;

        // Deux murs qui se croisent en leur milieu ne partagent aucune arête : à tester à part
        if (m_murHorizontal[l][c] || m_murVretical[l][c]) return false;

        Sommet a1, a2, b1, b2;
        if (horizontal) {
            a1 = sommet(l, c);     a2 = sommet(l + 1, c);
            b1 = sommet(l, c + 1); b2 = sommet(l + 1, c + 1);
        } else {
            a1 = sommet(l, c);     a2 = sommet(l, c + 1);
            b1 = sommet(l + 1, c); b2 = sommet(l + 1, c + 1);
        }

        // Si une des deux arêtes manque déjà, le mur chevauche un autre mur
        if (!m_graphe.existeArete(a1, a2) || !m_graphe.existeArete(b1, b2)) return false;

        m_graphe.supprimerArete(a1, a2);
        m_graphe.supprimerArete(b1, b2);

        if (!valide.test(m_graphe)) {
            m_graphe.ajouterArete(a1, a2);
            m_graphe.ajouterArete(b1, b2);
            return false;
        }

        if (horizontal) m_murHorizontal[l][c] = true; else m_murVretical[l][c] = true;
        return true;
    }
}
