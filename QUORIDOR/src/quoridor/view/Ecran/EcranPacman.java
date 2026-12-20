package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.PartiePacman;
import quoridor.utils.Math.Sommet;

import java.awt.*;

/** Écran de jeu du mode Pacman. */
public class EcranPacman extends EcranDeJeu {

    private static final Color[] COULEURS_FANTOMES = {
            new Color(200, 40, 40), new Color(230, 140, 200), new Color(40, 180, 220), new Color(230, 150, 40)
    };

    public EcranPacman(QuoridorController controller) {
        super(controller);
    }

    private PartiePacman partiePacman() { return (PartiePacman) getPartie(); }

    /** Dessine Pacman, les fantômes et les Pac-gommes. */
    @Override
    protected void dessinerPions() {
        PartiePacman partie = partiePacman();

        for (Sommet gomme : partie.getPositionsPacGommes()) {
            dessinerPastille(gomme, new Color(230, 200, 40));
        }

        dessinerPion(partie.getPacman().getPosition(), new Color(240, 210, 30));

        int i = 0;
        for (Joueur fantome : partie.getFantomes()) {
            dessinerPion(fantome.getPosition(), COULEURS_FANTOMES[i % COULEURS_FANTOMES.length]);
            i++;
        }
    }

    /** Vies de Pacman et scores (G3). */
    @Override
    protected void dessinerInfosSupplementaires(int x, int y) {
        PartiePacman partie = partiePacman();
        ecrireTexte("Vies de Pac-Man : " + partie.getNbViesPacman(), x, y); y += 17;
        ecrireTexte("Pac-gommes mangées : " + partie.getNbGommesPrises() + "/" + partie.getNbGommesTotal(), x, y); y += 17;
        ecrireTexte("Pac-Man touché : " + partie.getNbPacmanTouche() + " fois", x, y);
    }
}
