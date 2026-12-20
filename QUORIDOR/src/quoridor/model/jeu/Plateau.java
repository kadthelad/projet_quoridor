package quoridor.model.jeu;

import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Grille de jeu : une case = un sommet du graphe, un passage libre = une arête.
 * Poser un mur revient à supprimer les 2 arêtes qu'il coupe.
 */
public class Plateau {

    private final Parametres m_parametres;
    private final Graphe m_graphe;
    private final int m_taille;
    // Un mur (l, c) est ancré au croisement des cases (l,c), (l,c+1), (l+1,c) et (l+1,c+1)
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

    public boolean caseValide(int ligne, int colonne) {
        return ligne >= 0 && colonne >= 0 && ligne < m_taille && colonne < m_taille;
    }

    /** Case décalée de (dl, dc) par rapport à s, ou null si elle sort du plateau. */
    public Sommet sommetRelatif(Sommet s, int dl, int dc) {
        int l = ligne(s) + dl;
        int c = colonne(s) + dc;
        if (!caseValide(l, c)) return null;
        return sommet(l, c);
    }

    /** Il y a taille-1 ancrages de mur par ligne et par colonne. */
    public boolean emplacementValide(int l, int c) {
        return l >= 0 && c >= 0 && l < m_taille - 1 && c < m_taille - 1;
    }

    /** @return true si un mur, horizontal ou vertical, est ancré en (l, c). */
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

    public boolean murPresent(int l, int c, boolean horizontal) {
        return horizontal ? murHorizontalPresent(l, c) : murVerticalPresent(l, c);
    }

    /** Même ancrage = deux murs qui se croisent ; arête déjà coupée = deux murs qui se chevauchent. */
    public boolean murChevauche(int l, int c, boolean horizontal) {
        if (!emplacementValide(l, c)) return false;
        if (murPresent(l, c)) return true;
        Sommet[] extremites = extremitesMur(l, c, horizontal);
        return !m_graphe.existeArete(extremites[0], extremites[1])
                || !m_graphe.existeArete(extremites[2], extremites[3]);
    }

    /** @return les murs posés, chacun sous la forme {ligne, colonne, 1 si horizontal / 0 si vertical}. */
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

    /**
     * Pose un mur de 2 cases ancré en (l, c). Le mur est d'abord posé dans le graphe, puis la règle
     * "valide" est testée ; si elle échoue, les arêtes sont remises et le mur est refusé.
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

    /** Enlève un mur et rend les deux passages qu'il coupait. */
    public boolean retirerMur(int l, int c, boolean horizontal) {
        if (!murPresent(l, c, horizontal)) return false;

        Sommet[] e = extremitesMur(l, c, horizontal);
        m_graphe.ajouterArete(e[0], e[1]);
        m_graphe.ajouterArete(e[2], e[3]);
        if (horizontal) m_murHorizontal[l][c] = false; else m_murVertical[l][c] = false;
        return true;
    }

    public void retirerTousLesMurs() {
        for (int[] mur : getMurs()) {
            retirerMur(mur[0], mur[1], mur[2] == 1);
        }
    }

    /** {a1, a2, b1, b2} : un mur coupe les arêtes a1-a2 et b1-b2. */
    private Sommet[] extremitesMur(int l, int c, boolean horizontal) {
        if (horizontal) {
            return new Sommet[]{sommet(l, c), sommet(l + 1, c), sommet(l, c + 1), sommet(l + 1, c + 1)};
        }
        return new Sommet[]{sommet(l, c), sommet(l, c + 1), sommet(l + 1, c), sommet(l + 1, c + 1)};
    }
}
