package quoridor.view.Ecran;

import quoridor.model.jeu.Plateau;
import quoridor.utils.Math.Sommet;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Composant qui dessine un plateau (cases, murs, aides visuelles) et qui convertit une position
 * de souris en case ou en emplacement de mur. Utilisé par l'écran de jeu et par l'écran de placement.
 *
 * La taille des cases est recalculée à chaque dessin : le plateau s'adapte à la taille de la fenêtre.
 * Pour dessiner des pions par-dessus, on redéfinit dessinerContenu() (patron de méthode).
 */
public class PanneauPlateau extends JPanel {

    private Plateau m_plateau;

    // Couleurs du plateau (celles du thème classique par défaut, changées en mode Pac-Man)
    private Color m_couleur_rainure = Theme.PLATEAU_RAINURE;
    private Color m_couleur_case = Theme.PLATEAU_CASE;
    private Color m_couleur_mur = Theme.PLATEAU_MUR;
    private Color m_couleur_case_possible = Theme.CASE_POSSIBLE;
    private Color m_couleur_trace = Theme.TRACE_DEPLACEMENT;

    // Aides visuelles
    private List<Sommet> m_cases_possibles = new ArrayList<>();
    private int[] m_apercu_mur;          // {ligne, colonne, 1 = horizontal / 0 = vertical}, ou null
    private Color m_couleur_apercu;
    private int[] m_dernier_mur;         // même format, ou null
    private Sommet m_dernier_depart;
    private Sommet m_derniere_arrivee;

    public PanneauPlateau() {
        setOpaque(false);                 // on voit le fond de l'écran autour du plateau
        setPreferredSize(new Dimension(600, 600));
        setMinimumSize(new Dimension(300, 300));
    }

    // =====================================================================
    // Réglages
    // =====================================================================

    public void setPlateau(Plateau plateau) {
        m_plateau = plateau;
        effacerAides();
    }

    public void setCouleurs(Color rainure, Color caseCouleur, Color mur, Color casePossible, Color trace) {
        m_couleur_rainure = rainure;
        m_couleur_case = caseCouleur;
        m_couleur_mur = mur;
        m_couleur_case_possible = casePossible;
        m_couleur_trace = trace;
        repaint();
    }

    public void setCasesPossibles(List<Sommet> cases) {
        m_cases_possibles = (cases == null) ? new ArrayList<>() : new ArrayList<>(cases);
        repaint();
    }

    /** Affiche (ou cache, si mur == null) un mur transparent à l'endroit survolé par la souris. */
    public void setApercuMur(int[] mur, Color couleur) {
        m_apercu_mur = mur;
        m_couleur_apercu = couleur;
        repaint();
    }

    public void setDernierMur(int ligne, int colonne, boolean horizontal) {
        m_dernier_mur = new int[]{ligne, colonne, horizontal ? 1 : 0};
        m_dernier_depart = null;
        m_derniere_arrivee = null;
        repaint();
    }

    public void setDernierDeplacement(Sommet depart, Sommet arrivee) {
        m_dernier_depart = depart;
        m_derniere_arrivee = arrivee;
        m_dernier_mur = null;
        repaint();
    }

    public void effacerAides() {
        m_cases_possibles = new ArrayList<>();
        m_apercu_mur = null;
        m_dernier_mur = null;
        m_dernier_depart = null;
        m_derniere_arrivee = null;
        repaint();
    }

    // =====================================================================
    // Géométrie : tout est calculé à partir de la taille actuelle du composant
    // =====================================================================

    private int taille() {
        return (m_plateau == null) ? 9 : m_plateau.getTaille();
    }

    /** Distance entre le début d'une case et le début de la suivante (case + rainure). */
    private int pas() {
        int disponible = Math.min(getWidth(), getHeight()) - 2 * Theme.MARGE_PLATEAU;
        return Math.max(12, disponible / taille());
    }

    private int epaisseurMur() {
        return Math.max(4, (int) Math.round(pas() * Theme.RATIO_EPAISSEUR_MUR));
    }

    public int tailleCase() {
        return pas() - epaisseurMur();
    }

    private int cote() {
        return taille() * pas() - epaisseurMur();
    }

    private int origineX() { return (getWidth() - cote()) / 2; }

    private int origineY() { return (getHeight() - cote()) / 2; }

    private int xCase(int colonne) { return origineX() + colonne * pas(); }

    private int yCase(int ligne) { return origineY() + ligne * pas(); }

    public int xCentre(Sommet s) { return xCase(m_plateau.colonne(s)) + tailleCase() / 2; }

    public int yCentre(Sommet s) { return yCase(m_plateau.ligne(s)) + tailleCase() / 2; }

    /** Rectangle occupé à l'écran par le mur (ligne, colonne, horizontal). */
    private Rectangle rectangleMur(int ligne, int colonne, boolean horizontal) {
        if (horizontal) {
            return new Rectangle(xCase(colonne), yCase(ligne) + tailleCase(), 2 * tailleCase() + epaisseurMur(), epaisseurMur());
        }
        return new Rectangle(xCase(colonne) + tailleCase(), yCase(ligne), epaisseurMur(), 2 * tailleCase() + epaisseurMur());
    }

    // =====================================================================
    // Souris -> case ou emplacement de mur
    // =====================================================================

    /** @return {ligne, colonne} de la case sous la souris, ou null (hors plateau ou dans une rainure). */
    public int[] caseSous(int x, int y) {
        if (m_plateau == null) return null;
        int rx = x - origineX();
        int ry = y - origineY();
        if (rx < 0 || ry < 0) return null;
        int colonne = rx / pas();
        int ligne = ry / pas();
        if (colonne >= taille() || ligne >= taille()) return null;
        if (rx % pas() >= tailleCase() || ry % pas() >= tailleCase()) return null;
        return new int[]{ligne, colonne};
    }

    /**
     * @return {ligne, colonne, 1 = horizontal / 0 = vertical} de l'emplacement de mur sous la souris, ou null.
     * Un mur fait 2 cases de long : on le centre au mieux sur la position de la souris.
     */
    public int[] murSous(int x, int y) {
        if (m_plateau == null) return null;
        int rx = x - origineX();
        int ry = y - origineY();
        if (rx < 0 || ry < 0 || rx >= cote() || ry >= cote()) return null;

        int colonne = rx / pas();
        int ligne = ry / pas();
        boolean entreDeuxColonnes = rx % pas() >= tailleCase();
        boolean entreDeuxLignes = ry % pas() >= tailleCase();
        if (entreDeuxColonnes == entreDeuxLignes) return null;   // dans une case, ou au croisement de deux rainures

        if (entreDeuxColonnes) {
            // Mur vertical entre les colonnes colonne et colonne+1 : la souris est dans la case "ligne"
            int ancrage = (ry % pas() < tailleCase() / 2) ? ligne - 1 : ligne;
            return new int[]{borner(ancrage, 0, taille() - 2), colonne, 0};
        }
        // Mur horizontal entre les lignes ligne et ligne+1
        int ancrage = (rx % pas() < tailleCase() / 2) ? colonne - 1 : colonne;
        return new int[]{ligne, borner(ancrage, 0, taille() - 2), 1};
    }

    /** @return le mur déjà posé qui est dessiné sous la souris ({ligne, colonne, 1/0}), ou null. */
    public int[] murExistantSous(int x, int y) {
        if (m_plateau == null) return null;
        for (int[] mur : m_plateau.getMurs()) {
            Rectangle zone = rectangleMur(mur[0], mur[1], mur[2] == 1);
            zone.grow(2, 2);   // un peu de tolérance pour viser
            if (zone.contains(x, y)) return mur;
        }
        return null;
    }

    private static int borner(int valeur, int min, int max) {
        return Math.max(min, Math.min(max, valeur));
    }

    // =====================================================================
    // Dessin
    // =====================================================================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (m_plateau == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dessinerCases(g2);
        dessinerCasesPossibles(g2);
        dessinerDernierDeplacement(g2);
        dessinerMurs(g2);
        dessinerApercuMur(g2);
        dessinerContenu(g2);

        g2.dispose();
    }

    /** À redéfinir pour dessiner par-dessus le plateau (pions, pac-gommes...). */
    protected void dessinerContenu(Graphics2D g) { }

    private void dessinerCases(Graphics2D g) {
        int bord = epaisseurMur();
        g.setColor(m_couleur_rainure);
        g.fillRoundRect(origineX() - bord, origineY() - bord, cote() + 2 * bord, cote() + 2 * bord, 2 * bord, 2 * bord);

        int arrondi = Math.max(4, tailleCase() / 6);
        g.setColor(m_couleur_case);
        for (int l = 0; l < taille(); l++) {
            for (int c = 0; c < taille(); c++) {
                g.fillRoundRect(xCase(c), yCase(l), tailleCase(), tailleCase(), arrondi, arrondi);
            }
        }
    }

    private void dessinerCasesPossibles(Graphics2D g) {
        int rayon = Math.max(4, tailleCase() / 6);
        g.setColor(m_couleur_case_possible);
        for (Sommet s : m_cases_possibles) {
            g.fillOval(xCentre(s) - rayon, yCentre(s) - rayon, 2 * rayon, 2 * rayon);
        }
    }

    /** Trait entre l'ancienne et la nouvelle case du dernier pion déplacé, et un rond sur l'ancienne case. */
    private void dessinerDernierDeplacement(Graphics2D g) {
        if (m_dernier_depart == null || m_derniere_arrivee == null) return;
        int rayon = tailleCase() / 3;
        g.setColor(m_couleur_trace);
        g.setStroke(new BasicStroke(Math.max(2, tailleCase() / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(xCentre(m_dernier_depart), yCentre(m_dernier_depart), xCentre(m_derniere_arrivee), yCentre(m_derniere_arrivee));
        g.drawOval(xCentre(m_dernier_depart) - rayon, yCentre(m_dernier_depart) - rayon, 2 * rayon, 2 * rayon);
        g.setStroke(new BasicStroke(1));
    }

    private void dessinerMurs(Graphics2D g) {
        for (int[] mur : m_plateau.getMurs()) {
            boolean dernier = m_dernier_mur != null
                    && mur[0] == m_dernier_mur[0] && mur[1] == m_dernier_mur[1] && mur[2] == m_dernier_mur[2];
            g.setColor(dernier ? Theme.MUR_DERNIER : m_couleur_mur);
            remplirMur(g, mur);
        }
    }

    private void dessinerApercuMur(Graphics2D g) {
        if (m_apercu_mur == null || m_couleur_apercu == null) return;
        g.setColor(m_couleur_apercu);
        remplirMur(g, m_apercu_mur);
    }

    private void remplirMur(Graphics2D g, int[] mur) {
        Rectangle r = rectangleMur(mur[0], mur[1], mur[2] == 1);
        g.fillRoundRect(r.x, r.y, r.width, r.height, epaisseurMur(), epaisseurMur());
    }

    // =====================================================================
    // Pions : méthodes utilisées par les écrans dans dessinerContenu()
    // =====================================================================

    /** Pion rond du mode classique, avec un numéro au centre (lisible même sans voir les couleurs). */
    public void dessinerPion(Graphics2D g, Sommet s, Color couleur, String texte, boolean actif) {
        int rayon = (int) (tailleCase() * 0.36);
        int x = xCentre(s);
        int y = yCentre(s);
        if (actif) dessinerHalo(g, x, y, rayon);

        g.setColor(couleur);
        g.fillOval(x - rayon, y - rayon, 2 * rayon, 2 * rayon);
        g.setColor(Theme.CONTOUR_PION);
        g.drawOval(x - rayon, y - rayon, 2 * rayon, 2 * rayon);

        g.setColor(Theme.TEXTE_PION);
        g.setFont(new Font(Theme.NOM_POLICE, Font.BOLD, Math.max(10, rayon)));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(texte, x - fm.stringWidth(texte) / 2, y + fm.getAscent() / 2 - 2);
    }

    public void dessinerPacGomme(Graphics2D g, Sommet s) {
        int rayon = Math.max(4, (int) (tailleCase() * 0.17));
        g.setColor(Theme.PAC_GOMME);
        g.fillOval(xCentre(s) - rayon, yCentre(s) - rayon, 2 * rayon, 2 * rayon);
    }

    /** Pac-Man : un disque jaune avec une bouche (un arc de cercle de 290°). */
    public void dessinerPacman(Graphics2D g, Sommet s, boolean actif) {
        int rayon = (int) (tailleCase() * 0.38);
        int x = xCentre(s);
        int y = yCentre(s);
        if (actif) dessinerHalo(g, x, y, rayon);

        g.setColor(Theme.PACMAN);
        g.fillArc(x - rayon, y - rayon, 2 * rayon, 2 * rayon, 35, 290);
        int oeil = Math.max(2, rayon / 5);
        g.setColor(Theme.PACMAN_RAINURE);
        g.fillOval(x - oeil / 2, y - rayon / 2 - oeil / 2, oeil, oeil);
    }

    /** Fantôme : demi-disque + rectangle + bas en vagues, et deux yeux. */
    public void dessinerFantome(Graphics2D g, Sommet s, Color couleur, boolean actif) {
        int rayon = (int) (tailleCase() * 0.36);
        int x = xCentre(s);
        int y = yCentre(s);
        if (actif) dessinerHalo(g, x, y, rayon);

        int gauche = x - rayon;
        int haut = y - rayon;
        int largeur = 2 * rayon;
        g.setColor(couleur);
        g.fillArc(gauche, haut, largeur, largeur, 0, 180);              // tête
        g.fillRect(gauche, y, largeur, rayon * 2 / 3);                  // corps
        int vague = largeur / 3;
        for (int i = 0; i < 3; i++) {                                   // bas en vagues
            g.fillOval(gauche + i * vague, y + rayon * 2 / 3 - vague / 2, vague, vague);
        }

        int oeil = Math.max(4, rayon / 2);
        int pupille = Math.max(2, oeil / 2);
        int yOeil = y - rayon / 2;
        for (int centre : new int[]{x - rayon / 3, x + rayon / 3}) {
            g.setColor(Theme.YEUX_FANTOME);
            g.fillOval(centre - oeil / 2, yOeil, oeil, oeil);
            g.setColor(Theme.PUPILLES_FANTOME);
            g.fillOval(centre - pupille / 2 + oeil / 8, yOeil + oeil / 4, pupille, pupille);
        }
    }

    /** Anneau doré autour du pion dont c'est le tour. */
    private void dessinerHalo(Graphics2D g, int x, int y, int rayon) {
        int r = rayon + Math.max(3, rayon / 4);
        g.setColor(Theme.HALO_JOUEUR_ACTIF);
        g.setStroke(new BasicStroke(Math.max(2, rayon / 6f)));
        g.drawOval(x - r, y - r, 2 * r, 2 * r);
        g.setStroke(new BasicStroke(1));
    }
}
