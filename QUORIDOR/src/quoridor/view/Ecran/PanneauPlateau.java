package quoridor.view.Ecran;

import quoridor.model.jeu.Plateau;
import quoridor.utils.Math.Sommet;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Dessine un plateau (cases, murs, aides visuelles) et convertit la souris en case ou en emplacement de mur.
 * La taille des cases est recalculée à chaque dessin pour suivre la taille de la fenêtre.
 * Les pions sont dessinés en redéfinissant dessinerContenu() (patron de méthode).
 */
public class PanneauPlateau extends JPanel {

    private Plateau m_plateau;

    private Color m_couleur_rainure = Theme.PLATEAU_RAINURE;
    private Color m_couleur_case = Theme.PLATEAU_CASE;
    private Color m_couleur_mur = Theme.PLATEAU_MUR;
    private Color m_couleur_case_possible = Theme.CASE_POSSIBLE;
    private BufferedImage m_image_mur_horizontal = Theme.image(Theme.IMAGE_MUR_HORIZONTAL);
    private BufferedImage m_image_mur_vertical = Theme.image(Theme.IMAGE_MUR_VERTICAL);

    private List<Sommet> m_cases_possibles = new ArrayList<>();
    private int[] m_apercu_mur;          // {ligne, colonne, 1 = horizontal / 0 = vertical}
    private Color m_couleur_apercu;
    private int[] m_dernier_mur;
    private Sommet m_ancienne_position;

    public PanneauPlateau() {
        setOpaque(false);
        setPreferredSize(new Dimension(600, 600));
        setMinimumSize(new Dimension(300, 300));
    }

    public void setPlateau(Plateau plateau) {
        m_plateau = plateau;
        effacerAides();
    }

    /** Couleurs "arcade" du mode Pac-Man ; les murs y sont dessinés en couleur, sans image. */
    public void utiliserStylePacman() {
        m_couleur_rainure = Theme.PACMAN_RAINURE;
        m_couleur_case = Theme.PACMAN_CASE;
        m_couleur_mur = Theme.PACMAN_MUR;
        m_couleur_case_possible = Theme.PACMAN_CASE_POSSIBLE;
        m_image_mur_horizontal = null;
        m_image_mur_vertical = null;
        repaint();
    }

    public void setCasesPossibles(List<Sommet> cases) {
        m_cases_possibles = (cases == null) ? new ArrayList<>() : new ArrayList<>(cases);
        repaint();
    }

    /** Mur transparent à l'endroit survolé (mur == null pour le cacher). */
    public void setApercuMur(int[] mur, Color couleur) {
        m_apercu_mur = mur;
        m_couleur_apercu = couleur;
        repaint();
    }

    public void setDernierMur(int ligne, int colonne, boolean horizontal) {
        m_dernier_mur = new int[]{ligne, colonne, horizontal ? 1 : 0};
        m_ancienne_position = null;
        repaint();
    }

    /** Point gris sur la case que le dernier pion déplacé vient de quitter. */
    public void setAnciennePosition(Sommet position) {
        m_ancienne_position = position;
        m_dernier_mur = null;
        repaint();
    }

    public void effacerAides() {
        m_cases_possibles = new ArrayList<>();
        m_apercu_mur = null;
        m_dernier_mur = null;
        m_ancienne_position = null;
        repaint();
    }

    // ===== Géométrie =====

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

    /** Un mur couvre 2 cases et la rainure entre elles. */
    private Rectangle rectangleMur(int ligne, int colonne, boolean horizontal) {
        if (horizontal) {
            return new Rectangle(xCase(colonne), yCase(ligne) + tailleCase(), 2 * tailleCase() + epaisseurMur(), epaisseurMur());
        }
        return new Rectangle(xCase(colonne) + tailleCase(), yCase(ligne), epaisseurMur(), 2 * tailleCase() + epaisseurMur());
    }

    // ===== Souris =====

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

    /** @return {ligne, colonne, 1 = horizontal / 0 = vertical} de l'emplacement de mur sous la souris, ou null. */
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

        // Un mur fait 2 cases : on l'ancre sur la case survolée et sa voisine la plus proche de la souris
        if (entreDeuxColonnes) {
            int ancrage = (ry % pas() < tailleCase() / 2) ? ligne - 1 : ligne;
            return new int[]{borner(ancrage, 0, taille() - 2), colonne, 0};
        }
        int ancrage = (rx % pas() < tailleCase() / 2) ? colonne - 1 : colonne;
        return new int[]{ligne, borner(ancrage, 0, taille() - 2), 1};
    }

    /** @return le mur déjà posé qui est sous la souris, ou null. */
    public int[] murExistantSous(int x, int y) {
        if (m_plateau == null) return null;
        for (int[] mur : m_plateau.getMurs()) {
            Rectangle zone = rectangleMur(mur[0], mur[1], mur[2] == 1);
            zone.grow(2, 2);
            if (zone.contains(x, y)) return mur;
        }
        return null;
    }

    private static int borner(int valeur, int min, int max) {
        return Math.max(min, Math.min(max, valeur));
    }

    // ===== Dessin =====

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (m_plateau == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        dessinerCases(g2);
        if (m_ancienne_position != null) {
            dessinerImage(g2, Theme.image(Theme.IMAGE_ANCIENNE_POSITION), m_ancienne_position,
                    Theme.TAILLE_ANCIENNE_POSITION, Theme.ANCIENNE_POSITION);
        }
        dessinerCasesPossibles(g2);
        dessinerMurs(g2);
        if (m_apercu_mur != null && m_couleur_apercu != null) {
            g2.setColor(m_couleur_apercu);
            remplirMur(g2, m_apercu_mur);
        }
        dessinerContenu(g2);

        g2.dispose();
    }

    /** À redéfinir pour dessiner les pions par-dessus le plateau. */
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

    private void dessinerMurs(Graphics2D g) {
        for (int[] mur : m_plateau.getMurs()) {
            Rectangle r = rectangleMur(mur[0], mur[1], mur[2] == 1);
            BufferedImage image = (mur[2] == 1) ? m_image_mur_horizontal : m_image_mur_vertical;
            if (image != null) {
                g.drawImage(image, r.x, r.y, r.width, r.height, null);
            } else {
                g.setColor(m_couleur_mur);
                remplirMur(g, mur);
            }
            boolean dernier = m_dernier_mur != null
                    && mur[0] == m_dernier_mur[0] && mur[1] == m_dernier_mur[1] && mur[2] == m_dernier_mur[2];
            if (dernier) {
                g.setColor(Theme.MUR_DERNIER);
                remplirMur(g, mur);
            }
        }
    }

    private void remplirMur(Graphics2D g, int[] mur) {
        Rectangle r = rectangleMur(mur[0], mur[1], mur[2] == 1);
        g.fillRoundRect(r.x, r.y, r.width, r.height, epaisseurMur(), epaisseurMur());
    }

    // ===== Pions : utilisés par les écrans dans dessinerContenu() =====

    /** Image centrée sur la case s, sur la proportion echelle de la case ; un rond de couleur si l'image manque. */
    public void dessinerImage(Graphics2D g, BufferedImage image, Sommet s, double echelle, Color secours) {
        int taille = (int) (tailleCase() * echelle);
        int x = xCentre(s) - taille / 2;
        int y = yCentre(s) - taille / 2;
        if (image != null) {
            g.drawImage(image, x, y, taille, taille, null);
        } else {
            g.setColor(secours);
            g.fillOval(x + taille / 6, y + taille / 6, taille * 2 / 3, taille * 2 / 3);
        }
    }

    /** Anneau doré autour du pion dont c'est le tour. */
    public void dessinerHalo(Graphics2D g, Sommet s) {
        int rayon = tailleCase() / 2 - 1;
        g.setColor(Theme.HALO_JOUEUR_ACTIF);
        g.setStroke(new BasicStroke(Math.max(2, tailleCase() / 18f)));
        g.drawOval(xCentre(s) - rayon, yCentre(s) - rayon, 2 * rayon, 2 * rayon);
        g.setStroke(new BasicStroke(1));
    }
}
