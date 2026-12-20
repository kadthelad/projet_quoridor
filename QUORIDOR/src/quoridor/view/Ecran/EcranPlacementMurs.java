package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Parametres;
import quoridor.model.jeu.PartiePacman;

import javax.swing.*;
import java.awt.*;

/**
 * Écran de placement des murs en mode Pac-Man (G2) : aperçu des 6 murs (fixes ou aléatoires)
 * avant de démarrer la partie.
 * F1 niveau 1 (fixe) et niveau 2 (aléatoire) sont proposés ; le placement manuel (niveau 3) ne l'est
 * pas, faute de temps (voir le rapport de conception).
 */
public class EcranPlacementMurs extends JPanel {

    private final QuoridorController m_controller;
    private final Parametres m_parametres;
    private PartiePacman m_apercu;
    private final Apercu m_panneauApercu;

    public EcranPlacementMurs(QuoridorController controller, Parametres parametres) {
        m_controller = controller;
        m_parametres = parametres;
        m_apercu = controller.creerApercuPacman(parametres, false);

        setLayout(new BorderLayout());

        JLabel titre = new JLabel("Placement des murs (mode Pac-Man)", SwingConstants.CENTER);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 22f));
        titre.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        add(titre, BorderLayout.NORTH);

        m_panneauApercu = new Apercu();
        add(m_panneauApercu, BorderLayout.CENTER);

        JPanel boutons = new JPanel();
        JButton btnAleatoire = new JButton("Nouveau placement aléatoire");
        btnAleatoire.addActionListener(e -> regenererAleatoire());
        JButton btnDemarrer = new JButton("Démarrer la partie");
        btnDemarrer.addActionListener(e -> m_controller.demarrerPartiePacman(m_apercu));
        boutons.add(btnAleatoire);
        boutons.add(btnDemarrer);
        add(boutons, BorderLayout.SOUTH);
    }

    private void regenererAleatoire() {
        m_apercu = m_controller.creerApercuPacman(m_parametres, true);
        m_panneauApercu.repaint();
    }

    /** Dessine uniquement le plateau et les murs de l'aperçu courant (pas de pions, pas de clics). */
    private class Apercu extends JPanel {
        private static final int CASE = 36, MUR = 10, MARGE = 20;

        Apercu() {
            setPreferredSize(new Dimension(700, 700));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            int taille = m_apercu.getPlateau().getTaille();
            int pas = CASE + MUR;

            g2.setColor(new Color(235, 220, 190));
            g2.fillRect(MARGE, MARGE, taille * CASE + (taille - 1) * MUR, taille * CASE + (taille - 1) * MUR);
            for (int l = 0; l < taille; l++) {
                for (int c = 0; c < taille; c++) {
                    g2.setColor(new Color(250, 240, 220));
                    g2.fillRect(MARGE + c * pas, MARGE + l * pas, CASE, CASE);
                    g2.setColor(new Color(160, 140, 110));
                    g2.drawRect(MARGE + c * pas, MARGE + l * pas, CASE, CASE);
                }
            }

            g2.setColor(new Color(120, 70, 30));
            for (int l = 0; l < taille - 1; l++) {
                for (int c = 0; c < taille - 1; c++) {
                    if (m_apercu.getPlateau().murHorizontalPresent(l, c)) {
                        g2.fillRect(MARGE + c * pas, MARGE + l * pas + CASE, 2 * CASE + MUR, MUR);
                    }
                    if (m_apercu.getPlateau().murVerticalPresent(l, c)) {
                        g2.fillRect(MARGE + c * pas + CASE, MARGE + l * pas, MUR, 2 * CASE + MUR);
                    }
                }
            }
        }
    }
}
