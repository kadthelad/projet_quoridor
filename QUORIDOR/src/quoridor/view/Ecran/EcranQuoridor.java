package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;

/** Écran de jeu du mode classique (2 ou 4 joueurs). */
public class EcranQuoridor extends EcranDeJeu {

    public EcranQuoridor(QuoridorController controller) {
        super(controller);
    }

    @Override
    protected void dessinerPions(Graphics2D g) {
        Partie partie = getPartie();
        if (partie == null) return;
        Joueur courant = partie.estTerminee() ? null : partie.getJoueurCourant();
        for (Joueur j : partie.getJoueurs()) {
            if (j == courant) m_vue_plateau.dessinerHalo(g, j.getPosition());
            String image = Theme.IMAGES_PIONS[j.getId() % Theme.IMAGES_PIONS.length];
            m_vue_plateau.dessinerImage(g, Theme.image(image), j.getPosition(), Theme.TAILLE_PION, couleurJoueur(j));
        }
    }

    @Override
    protected Color couleurJoueur(Joueur joueur) {
        return Theme.COULEURS_JOUEURS[joueur.getId() % Theme.COULEURS_JOUEURS.length];
    }

    @Override
    protected void completerCarte(JPanel carte, Joueur joueur) {
        carte.add(Theme.creerTexte("Murs restants : " + joueur.getNbMurs() + "   (posés : " + joueur.getNbMursPoses() + ")"));
        carte.add(Theme.creerTexte("Déplacements : " + joueur.getNbDeplacements()));
    }

    @Override
    protected boolean modeAvecMurs() {
        return true;
    }
}
