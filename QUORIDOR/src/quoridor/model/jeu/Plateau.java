package quoridor.model.jeu;

import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Grille de jeu : mémorise les murs et tient à jour le graphe des déplacements possibles.
 * Une case = un sommet du graphe, un passage libre entre deux cases voisines = une arête.
 * Poser un mur = supprimer les 2 arêtes qu'il coupe.
 */
public class Plateau {

    private final Parametres m_parametres;
    private final Graphe m_graphe;
    private final int m_taille;
    // murs[l][c] : un mur ancré à l'intersection des cases (l,c), (l,c+1), (l+1,c), (l+1,c+1)
    private final boolean[][] m_murHorizontal;
    private final boolean[][] m_murVertical;

    public Plateau(Parametres parametres) {
        if (parametres == null) throw new IllegalArgumentException("Les paramètres ne peuvent pas être null");
        this.m_parametres = parametres;
        this.m_taille = parametres.getTaillePlateau();
        this.m_graphe = Graphe.creerGrille(m_taille);
        this.m_murHorizontal = new boolean[m_taille - 1][m_taille - 1];
        this.m_murVertical = new boolean[m_taille - 1][m_taille - 1];
    }

    public Graphe getM_graphe() { return m_graphe; }

    public int getTaille() { return m_taille; }

    public Sommet sommet(int ligne, int colonne) {
        return new Sommet(ligne * m_taille + colonne);
    }

    public int ligne(Sommet s) { return s.getId() / m_taille; }

    public int colonne(Sommet s) { return s.getId() % m_taille; }

    /** @return true si (ligne, colonne) est une case du plateau. */
    public boolean caseValide(int ligne, int colonne) {
        return ligne >= 0 && colonne >= 0 && ligne < m_taille && colonne < m_taille;
    }

    /** Sommet décalé de (dl, dc) par rapport à s, ou null si hors plateau. */
    public Sommet sommetRelatif(Sommet s, int dl, int dc) {
        int l = ligne(s) + dl;
        int c = colonne(s) + dc;
        if (!caseValide(l, c)) return null;
        return sommet(l, c);
    }

    // --- Murs : lecture ---

    /** @return true si (l, c) est un ancrage de mur possible (il y a taille-1 ancrages par ligne). */
    public boolean emplacementValide(int l, int c) {
        return l >= 0 && c >= 0 && l < m_taille - 1 && c < m_taille - 1;
    }

    /** @return true si un mur (horizontal ou vertical) est ancré en (l, c). */
    public boolean murPresent(int l, int c) {
        if (!emplacementValide(l, c)) return false;
        return m_murHorizontal[l][c] || m_murVertical[l][c];
    }

    public boolean murHorizontalPresent(int l, int c) {
        return emplacementValide(l, c) && m_murHorizontal[l][c];
    }

    public boolean murVerticalPresent(int l, int c) {
        return emplacementValide(l, c) && m_murVertical[l][c];
    }

    /** @return true si le mur (l, c, horizontal) est exactement à cet endroit. */
    public boolean murPresent(int l, int c, boolean horizontal) {
        return horizontal ? murHorizontalPresent(l, c) : murVerticalPresent(l, c);
    }

    /**
     * @return true si un mur posé en (l, c) chevaucherait un mur existant
     * (même ancrage = croisement en leur milieu, ou une des deux arêtes déjà coupée = chevauchement).
     */
    public boolean murChevauche(int l, int c, boolean horizontal) {
        if (!emplacementValide(l, c)) return false;   // hors plateau : c'est emplacementValide qui le signale
        if (murPresent(l, c)) return true;
        Sommet[] extremites = extremitesMur(l, c, horizontal);
        return !m_graphe.existeArete(extremites[0], extremites[1])
                || !m_graphe.existeArete(extremites[2], extremites[3]);
    }

    /** @return la liste des murs posés, chacun sous la forme {ligne, colonne, 1 si horizontal / 0 si vertical}. */
    public List<int[]> getMurs() {
        List<int[]> murs = new ArrayList<>();
        for (int l = 0; l < m_taille - 1; l++) {
            for (int c = 0; c < m_taille - 1; c++) {
                if (m_murHorizontal[l][c]) murs.add(new int[]{l, c, 1});
                if (m_murVertical[l][c]) murs.add(new int[]{l, c, 0});
            }
        }
        return murs;
    }

    // --- Murs : modification ---

    /**
     * Pose un mur de longueur 2 ancré en (ligne, colonne).
     * - Horizontal : bloque le passage entre les lignes l et l+1, sur les colonnes c et c+1
     * - Vertical : bloque le passage entre les colonnes c et c+1, sur les lignes l et l+1
     * "valide" sert à vérifier les règles du jeu une fois le mur posé
     * (par exemple : chaque joueur a encore un chemin vers son objectif).
     * Si le mur est refusé, le graphe est remis dans son état d'origine.
     * @return true si le mur a été posé
     */
    public boolean poserMur(int l, int c, boolean horizontal, Predicate<Graphe> valide) {
        if (!emplacementValide(l, c)) return false;
        if (murChevauche(l, c, horizontal)) return false;

        Sommet[] e = extremitesMur(l, c, horizontal);
        m_graphe.supprimerArete(e[0], e[1]);
        m_graphe.supprimerArete(e[2], e[3]);

        if (valide != null && !valide.test(m_graphe)) {
            m_graphe.ajouterArete(e[0], e[1]);
            m_graphe.ajouterArete(e[2], e[3]);
            return false;
        }

        if (horizontal) m_murHorizontal[l][c] = true; else m_murVertical[l][c] = true;
        return true;
    }

    /**
     * Enlève le mur (l, c, horizontal) et rend les deux passages qu'il coupait.
     * Sert à l'ordinateur (essayer un mur puis l'enlever) et au placement manuel en mode Pac-Man.
     * @return true si un mur a bien été enlevé
     */
    public boolean retirerMur(int l, int c, boolean horizontal) {
        if (!murPresent(l, c, horizontal)) return false;

        Sommet[] e = extremitesMur(l, c, horizontal);
        m_graphe.ajouterArete(e[0], e[1]);
        m_graphe.ajouterArete(e[2], e[3]);
        if (horizontal) m_murHorizontal[l][c] = false; else m_murVertical[l][c] = false;
        return true;
    }

    /** Enlève tous les murs du plateau. */
    public void retirerTousLesMurs() {
        for (int[] mur : getMurs()) {
            retirerMur(mur[0], mur[1], mur[2] == 1);
        }
    }

    /**
     * Les 4 cases concernées par un mur, rangées par paires d'arêtes coupées :
     * {a1, a2, b1, b2} -> le mur coupe les arêtes a1-a2 et b1-b2.
     */
    private Sommet[] extremitesMur(int l, int c, boolean horizontal) {
        if (horizontal) {
            return new Sommet[]{sommet(l, c), sommet(l + 1, c), sommet(l, c + 1), sommet(l + 1, c + 1)};
        }
        return new Sommet[]{sommet(l, c), sommet(l, c + 1), sommet(l + 1, c), sommet(l + 1, c + 1)};
    }
}
