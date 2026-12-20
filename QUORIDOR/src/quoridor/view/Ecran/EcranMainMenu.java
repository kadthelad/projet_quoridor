package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;

/** Fenêtre principale : affiche un écran (JPanel) à la fois, en commençant par l'accueil. */
public class EcranMainMenu extends JFrame {
    private final QuoridorController m_controller;
    private final JPanel m_panneau_accueil;

    public EcranMainMenu(QuoridorController controller) {
        super(Theme.TITRE_FENETRE);
        m_controller = controller;
        setSize(Theme.LARGEUR_FENETRE, Theme.HAUTEUR_FENETRE);
        setMinimumSize(new Dimension(Theme.LARGEUR_MIN_FENETRE, Theme.HAUTEUR_MIN_FENETRE));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        m_panneau_accueil = creerPanneauAccueil();
        changeEcran(m_panneau_accueil);

        setVisible(true);
    }

    private JPanel creerPanneauAccueil() {
        JPanel panel = new JPanel(new GridBagLayout());   // GridBagLayout sans contrainte : contenu centré
        Theme.stylerEcran(panel);

        JPanel contenu = new JPanel();
        contenu.setOpaque(false);
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));

        JLabel titre = Theme.creerTitre("QUORIDOR");
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sousTitre = Theme.creerTexteDiscret("Mode classique (2 ou 4 joueurs, contre l'ordinateur) et mode Pac-Man");
        sousTitre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnJouer = Theme.creerBoutonPrincipal("Nouvelle partie");
        btnJouer.addActionListener(e -> m_controller.afficherParametres());
        JButton btnQuitter = Theme.creerBouton("Quitter");
        btnQuitter.addActionListener(e -> System.exit(0));

        contenu.add(titre);
        contenu.add(Box.createVerticalStrut(6));
        contenu.add(sousTitre);
        contenu.add(Box.createVerticalStrut(36));
        contenu.add(btnJouer);
        contenu.add(Box.createVerticalStrut(Theme.ESPACEMENT));
        contenu.add(btnQuitter);

        panel.add(contenu);
        return panel;
    }

    public void changeEcran(JPanel ecran_panel) {
        setContentPane(ecran_panel);
        revalidate();
        repaint();
    }

    public void afficherAccueil() {
        changeEcran(m_panneau_accueil);
    }
}
