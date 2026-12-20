package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Partie;
import quoridor.model.jeu.PartiePacman;

import javax.swing.*;
import java.awt.*;

/** Écran de fin de partie (G4) : annonce le vainqueur, les scores en Pacman, et propose de recommencer. */
public class EcranFinDePartie extends JPanel {

    public EcranFinDePartie(QuoridorController controller, String vainqueur, Partie partie) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(80, 60, 80, 60));

        JLabel titre = new JLabel("Partie terminée");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 30f));
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel vainqueurLbl = new JLabel("Vainqueur : " + vainqueur);
        vainqueurLbl.setFont(vainqueurLbl.getFont().deriveFont(22f));
        vainqueurLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(titre);
        add(Box.createVerticalStrut(30));
        add(vainqueurLbl);
        add(Box.createVerticalStrut(20));

        if (partie instanceof PartiePacman pacman) {
            JLabel score1 = new JLabel("Pac-gommes mangées par Pac-Man : "
                    + pacman.getNbGommesPrises() + "/" + pacman.getNbGommesTotal());
            JLabel score2 = new JLabel("Nombre de fois où les fantômes ont touché Pac-Man : "
                    + pacman.getNbPacmanTouche());
            score1.setAlignmentX(Component.CENTER_ALIGNMENT);
            score2.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(score1);
            add(score2);
            add(Box.createVerticalStrut(20));
        }

        JButton btnRecommencer = new JButton("Recommencer");
        btnRecommencer.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRecommencer.addActionListener(e -> controller.recommencer());

        JButton btnMenu = new JButton("Retour au menu");
        btnMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnMenu.addActionListener(e -> controller.retourMenu());

        add(Box.createVerticalStrut(30));
        add(btnRecommencer);
        add(Box.createVerticalStrut(10));
        add(btnMenu);
    }
}
