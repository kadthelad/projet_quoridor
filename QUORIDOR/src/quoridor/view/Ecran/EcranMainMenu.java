package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;

import javax.swing.*;
import java.awt.*;

/** Fenêtre principale : affiche un seul écran (JPanel) à la fois. */
public class EcranMainMenu extends JFrame {
    private final QuoridorController m_controller;
    private final JPanel m_panneau_accueil;

    public EcranMainMenu(QuoridorController controller) {
        super( "Quoridor" );
        m_controller = controller;
        setSize( 750, 900 );
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        m_panneau_accueil = creerPanneauAccueil();
        changeEcran(m_panneau_accueil);

        setVisible(true);
    }

    private JPanel creerPanneauAccueil() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(Box.createVerticalStrut(20)); // 20px d'espace fixe

        JLabel lblTitle = new JLabel("PROJET SAE QUORIDOR");
        lblTitle.setFont(lblTitle.getFont().deriveFont(32f));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblTitle);
        panel.add(Box.createVerticalStrut(20)); // 20px d'espace fixe

        // Main Buttons
        JButton btnQuoridor = createMenuButton("Lancer une partie");
        btnQuoridor.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnQuoridor.addActionListener(actionEvent -> changeEcran(new EcranSettings(m_controller)));

        JButton btnQuitter = createMenuButton("Quitter");
        btnQuitter.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnQuitter.addActionListener(actionEvent -> System.exit(0));

        panel.add(btnQuoridor);
        panel.add(Box.createVerticalStrut(20));
        panel.add(btnQuitter);

        return panel;
    }

    private JButton createMenuButton(String texte) {
        Dimension btnDimensions = new Dimension(200, 50);
        JButton bouton = new JButton(texte);
        bouton.setMinimumSize(btnDimensions);
        bouton.setPreferredSize(btnDimensions);
        bouton.setMaximumSize(btnDimensions);
        bouton.setAlignmentX(Component.CENTER_ALIGNMENT);
        bouton.setFont(bouton.getFont().deriveFont(18f));
        bouton.setBackground(new Color(255, 177, 65));
        bouton.setBorder(BorderFactory.createLineBorder(new Color(229, 157, 55), 2));
        return bouton;
    }

    /** Remplace l'écran affiché par ecran_panel. */
    public void changeEcran(JPanel ecran_panel) {
        setContentPane(ecran_panel);
        revalidate();
        repaint();
    }

    /** Revient à l'écran d'accueil (depuis l'écran de fin de partie, par exemple). */
    public void afficherAccueil() {
        changeEcran(m_panneau_accueil);
    }
}
