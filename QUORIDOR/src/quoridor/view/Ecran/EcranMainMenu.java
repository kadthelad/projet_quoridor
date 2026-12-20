package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;

/** Fenêtre principale : affiche un seul écran (JPanel) à la fois, en commençant par l'accueil. */
public class EcranMainMenu extends JFrame {
    private final QuoridorController m_controller;
    private final JPanel m_panneau_accueil;

    public EcranMainMenu(QuoridorController controller) {
        super(Theme.TITRE_FENETRE);
        m_controller = controller;
        setSize(Theme.LARGEUR_FENETRE, Theme.HAUTEUR_FENETRE);
        setMinimumSize(new Dimension(Theme.LARGEUR_MIN_FENETRE, Theme.HAUTEUR_MIN_FENETRE));
        setLocationRelativeTo(null);   // fenêtre centrée sur l'écran
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        m_panneau_accueil = creerPanneauAccueil();
        changeEcran(m_panneau_accueil);

        setVisible(true);
    }

    private JPanel creerPanneauAccueil() {
        JPanel panel = new JPanel(new GridBagLayout());   // le contenu reste centré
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
        JButton btnRegles = Theme.creerBouton("Comment jouer ?");
        btnRegles.addActionListener(e -> afficherRegles());
        JButton btnQuitter = Theme.creerBouton("Quitter");
        btnQuitter.addActionListener(e -> System.exit(0));

        contenu.add(titre);
        contenu.add(Box.createVerticalStrut(6));
        contenu.add(sousTitre);
        contenu.add(Box.createVerticalStrut(36));
        contenu.add(btnJouer);
        contenu.add(Box.createVerticalStrut(Theme.ESPACEMENT));
        contenu.add(btnRegles);
        contenu.add(Box.createVerticalStrut(Theme.ESPACEMENT));
        contenu.add(btnQuitter);

        panel.add(contenu);
        return panel;
    }

    private void afficherRegles() {
        String texte = "<html><body style='width: 380px'>"
                + "<b>Mode classique</b><br>"
                + "À votre tour : déplacez votre pion d'une case (points verts) ou posez un mur "
                + "entre deux cases. Face à un pion, on peut sauter par-dessus. "
                + "Un mur ne doit jamais enfermer un joueur. Le premier qui atteint le bord opposé gagne.<br><br>"
                + "<b>Mode Pac-Man</b><br>"
                + "Pac-Man avance de 2 cases et doit manger les 4 pac-gommes. Après une pac-gomme, "
                + "il rejoue jusqu'à 3 cases et peut manger un fantôme. Les fantômes avancent d'une case "
                + "(2 s'ils voient Pac-Man en ligne droite) : s'ils l'attrapent, il perd une vie "
                + "et tout le monde revient au départ. Sans vie, les fantômes gagnent."
                + "</body></html>";
        JOptionPane.showMessageDialog(this, texte, "Comment jouer ?", JOptionPane.INFORMATION_MESSAGE);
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
