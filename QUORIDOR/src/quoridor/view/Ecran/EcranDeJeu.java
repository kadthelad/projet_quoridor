package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;
import quoridor.model.observer.QuoridorObserver;
import quoridor.utils.Math.Sommet;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Base des écrans de jeu : dessine le plateau et les murs, transmet les clics au contrôleur
 * et réagit aux notifications du modèle (patron Observateur).
 * Patron de méthode : seul dessinerPions() change selon le mode.
 */
public abstract class EcranDeJeu extends JPanel implements QuoridorObserver {

    protected static final int TAILLE_CASE = 48;
    protected static final int EPAISSEUR_MUR = 12;
    protected static final int MARGE = 30;
    protected static final int LARGEUR_PANNEAU_INFO = 230;

    private final QuoridorController m_controller;
    private int m_taille = 9;
    private Graphics2D m_graphique;   // disponible le temps d'un paintComponent, pour dessinerPions()

    public EcranDeJeu(QuoridorController controller) {
        m_controller = controller;
        setBackground(Color.WHITE);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                gererClic(e.getX(), e.getY());
            }
        });
    }

    protected QuoridorController getController() { return m_controller; }
    protected Partie getPartie() { return m_controller.getPartie(); }

    private int pas() { return TAILLE_CASE + EPAISSEUR_MUR; }

    // --- Clics : case ou emplacement de mur selon la zone cliquée ---

    private void gererClic(int x, int y) {
        if (getPartie() == null) return;
        x -= MARGE;
        y -= MARGE;
        if (x < 0 || y < 0) return;

        int pas = pas();
        int colonne = x / pas;
        int ligne = y / pas;
        if (colonne >= m_taille || ligne >= m_taille) return;

        boolean xDansCase = (x % pas) < TAILLE_CASE;
        boolean yDansCase = (y % pas) < TAILLE_CASE;

        if (xDansCase && yDansCase) {
            getController().clicCase(ligne, colonne);
        } else if (!xDansCase && yDansCase) {
            getController().clicMur(ligne, colonne, false);
        } else if (xDansCase) {
            getController().clicMur(ligne, colonne, true);
        }
        // sinon : clic dans un coin (intersection de deux emplacements de mur), ambigu, ignoré
    }

    // --- Dessin du plateau ---

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getPartie() == null) return;

        m_graphique = (Graphics2D) g;
        m_graphique.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dessinerGrille();
        dessinerMurs();
        dessinerPions();
        dessinerPanneauInfo();
    }

    private void dessinerGrille() {
        int cote = m_taille * TAILLE_CASE + (m_taille - 1) * EPAISSEUR_MUR;
        m_graphique.setColor(new Color(235, 220, 190));
        m_graphique.fillRect(MARGE, MARGE, cote, cote);
        for (int l = 0; l < m_taille; l++) {
            for (int c = 0; c < m_taille; c++) {
                int x = MARGE + c * pas();
                int y = MARGE + l * pas();
                m_graphique.setColor(new Color(250, 240, 220));
                m_graphique.fillRect(x, y, TAILLE_CASE, TAILLE_CASE);
                m_graphique.setColor(new Color(160, 140, 110));
                m_graphique.drawRect(x, y, TAILLE_CASE, TAILLE_CASE);
            }
        }
    }

    private void dessinerMurs() {
        m_graphique.setColor(new Color(120, 70, 30));
        var plateau = getPartie().getPlateau();
        for (int l = 0; l < m_taille - 1; l++) {
            for (int c = 0; c < m_taille - 1; c++) {
                if (plateau.murHorizontalPresent(l, c)) {
                    int x = MARGE + c * pas();
                    int y = MARGE + l * pas() + TAILLE_CASE;
                    m_graphique.fillRect(x, y, 2 * TAILLE_CASE + EPAISSEUR_MUR, EPAISSEUR_MUR);
                }
                if (plateau.murVerticalPresent(l, c)) {
                    int x = MARGE + c * pas() + TAILLE_CASE;
                    int y = MARGE + l * pas();
                    m_graphique.fillRect(x, y, EPAISSEUR_MUR, 2 * TAILLE_CASE + EPAISSEUR_MUR);
                }
            }
        }
    }

    private void dessinerPanneauInfo() {
        Partie partie = getPartie();
        int cote = m_taille * TAILLE_CASE + (m_taille - 1) * EPAISSEUR_MUR;
        int x = MARGE * 2 + cote;
        int y = MARGE + 10;

        m_graphique.setColor(Color.BLACK);
        m_graphique.setFont(m_graphique.getFont().deriveFont(Font.BOLD, 16f));
        m_graphique.drawString("Joueurs", x, y);
        y += 25;

        Joueur courant = partie.estTerminee() ? null : partie.getJoueurCourant();
        m_graphique.setFont(m_graphique.getFont().deriveFont(Font.PLAIN, 13f));
        for (Joueur j : partie.getJoueurs()) {
            boolean actif = (j == courant);
            m_graphique.setColor(actif ? new Color(200, 30, 30) : Color.BLACK);
            m_graphique.drawString((actif ? "-> " : "   ") + j.getNom(), x, y); y += 17;
            m_graphique.drawString("   murs restants : " + j.getNbMurs(), x, y); y += 17;
            m_graphique.drawString("   murs posés : " + j.getNbMursPoses(), x, y); y += 17;
            m_graphique.drawString("   déplacements : " + j.getNbDeplacements(), x, y); y += 24;
        }

        dessinerInfosSupplementaires(x, y);
    }

    /** Point d'extension pour les informations propres au mode (ex. vies/score en Pacman). */
    protected void dessinerInfosSupplementaires(int x, int y) { }

    // --- Utilitaires pour les sous-classes (conversion case <-> pixels, dessin d'un pion) ---

    protected int xCase(Sommet s) {
        return MARGE + getPartie().getPlateau().colonne(s) * pas() + TAILLE_CASE / 2;
    }

    protected int yCase(Sommet s) {
        return MARGE + getPartie().getPlateau().ligne(s) * pas() + TAILLE_CASE / 2;
    }

    protected void dessinerPion(Sommet position, Color couleur) {
        int rayon = TAILLE_CASE / 2 - 6;
        int x = xCase(position) - rayon;
        int y = yCase(position) - rayon;
        m_graphique.setColor(couleur);
        m_graphique.fillOval(x, y, 2 * rayon, 2 * rayon);
        m_graphique.setColor(Color.BLACK);
        m_graphique.drawOval(x, y, 2 * rayon, 2 * rayon);
    }

    protected void dessinerPastille(Sommet position, Color couleur) {
        int rayon = 6;
        int x = xCase(position) - rayon;
        int y = yCase(position) - rayon;
        m_graphique.setColor(couleur);
        m_graphique.fillOval(x, y, 2 * rayon, 2 * rayon);
    }

    /** Permet aux sous-classes d'écrire une ligne de texte dans le panneau d'informations. */
    protected void ecrireTexte(String texte, int x, int y) {
        m_graphique.setColor(Color.BLACK);
        m_graphique.drawString(texte, x, y);
    }

    // --- Notifications du modèle ---

    @Override
    public void partieCommencee(int taille, int nbJoueurs) {
        m_taille = taille;
        int cote = m_taille * TAILLE_CASE + (m_taille - 1) * EPAISSEUR_MUR;
        setPreferredSize(new Dimension(cote + 2 * MARGE + LARGEUR_PANNEAU_INFO, cote + 2 * MARGE));
        revalidate();
        repaint();
    }

    @Override
    public void pionDeplace(int idJoueur, int destination) {
        repaint();
    }

    @Override
    public void murPose(int ligne, int colonne, boolean horizontal) {
        repaint();
    }

    @Override
    public void joueurActifChange(int idJoueur) {
        repaint();
    }

    @Override
    public void partieTerminee(String vainqueur) {
        repaint();
    }

    // --- Dessin propre au mode ---

    /** Dessine les pions : pions classiques ou Pacman et fantômes selon le mode. */
    protected abstract void dessinerPions();
}
