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

    /** Dessine un pion par joueur, avec son numéro et sa couleur. */
    @Override
    protected void dessinerPions(Graphics2D g) {
        Partie partie = getPartie();
        if (partie == null) return;
        Joueur courant = partie.estTerminee() ? null : partie.getJoueurCourant();
        for (Joueur j : partie.getJoueurs()) {
            m_vue_plateau.dessinerPion(g, j.getPosition(), couleurJoueur(j), String.valueOf(j.getId() + 1), j == courant);
        }
    }

    @Override
    protected Color couleurJoueur(Joueur joueur) {
        return Theme.COULEURS_JOUEURS[joueur.getId() % Theme.COULEURS_JOUEURS.length];
    }

    /** Murs restants / posés et nombre de déplacements (G3). */
    @Override
    protected void completerCarte(JPanel carte, Joueur joueur) {
        carte.add(Theme.creerTexte("Murs restants : " + joueur.getNbMurs() + "   (posés : " + joueur.getNbMursPoses() + ")"));
        carte.add(Theme.creerTexte("Déplacements : " + joueur.getNbDeplacements()));
    }

    @Override
    protected String texteAide() {
        return "Cliquez sur une case marquée d'un point vert pour avancer.<br>"
                + "Passez la souris entre deux cases pour voir un mur : "
                + "vert = possible, rouge = interdit. Cliquez pour le poser.<br>"
                + "Objectif : atteindre le bord opposé.";
    }

    @Override
    protected boolean modeAvecMurs() {
        return true;
    }
}
