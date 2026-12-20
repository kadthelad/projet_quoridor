package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Joueur;

import java.awt.*;

/** Écran de jeu du mode classique. */
public class EcranQuoridor extends EcranDeJeu {

    private static final Color[] COULEURS = {
            new Color(40, 90, 200), new Color(200, 40, 40), new Color(40, 150, 60), new Color(180, 130, 20)
    };

    public EcranQuoridor(QuoridorController controller) {
        super(controller);
    }

    /** Dessine un pion classique par joueur, une couleur différente par indice. */
    @Override
    protected void dessinerPions() {
        for (Joueur j : getPartie().getJoueurs()) {
            dessinerPion(j.getPosition(), COULEURS[j.getId() % COULEURS.length]);
        }
    }
}
