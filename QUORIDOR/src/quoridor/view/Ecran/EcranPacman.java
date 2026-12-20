package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.PartiePacman;
import quoridor.utils.Math.Sommet;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;

/** Écran de jeu du mode Pac-Man. */
public class EcranPacman extends EcranDeJeu {

    public EcranPacman(QuoridorController controller) {
        super(controller);
        m_vue_plateau.setCouleurs(Theme.PACMAN_RAINURE, Theme.PACMAN_CASE, Theme.PACMAN_MUR,
                Theme.PACMAN_CASE_POSSIBLE, Theme.PACMAN_TRACE);
    }

    private PartiePacman partiePacman() { return (PartiePacman) getPartie(); }

    @Override
    protected void dessinerPions(Graphics2D g) {
        if (getPartie() == null) return;
        PartiePacman partie = partiePacman();
        Joueur courant = partie.estTerminee() ? null : partie.getJoueurCourant();
        dessinerElementsPacman(m_vue_plateau, g, partie, courant);
    }

    /**
     * Dessine les pac-gommes, les fantômes (sauf ceux qui ont été mangés) et Pac-Man.
     * Méthode statique : l'écran de placement des murs l'utilise aussi pour son aperçu.
     */
    public static void dessinerElementsPacman(PanneauPlateau vue, Graphics2D g, PartiePacman partie, Joueur actif) {
        for (Sommet gomme : partie.getPositionsPacGommes()) {
            vue.dessinerPacGomme(g, gomme);
        }
        for (Joueur fantome : partie.getFantomes()) {
            if (partie.estMange(fantome)) continue;
            vue.dessinerFantome(g, fantome.getPosition(), couleurFantome(fantome), fantome == actif);
        }
        vue.dessinerPacman(g, partie.getPacman().getPosition(), partie.getPacman() == actif);
    }

    private static Color couleurFantome(Joueur fantome) {
        return Theme.COULEURS_FANTOMES[(fantome.getId() - 1) % Theme.COULEURS_FANTOMES.length];
    }

    @Override
    protected Color couleurJoueur(Joueur joueur) {
        if (joueur.getId() == 0) return Theme.PACMAN;
        return couleurFantome(joueur);
    }

    /** Vies et pac-gommes pour Pac-Man, état de chaque fantôme (G3). */
    @Override
    protected void completerCarte(JPanel carte, Joueur joueur) {
        PartiePacman partie = partiePacman();
        if (joueur == partie.getPacman()) {
            carte.add(Theme.creerTexte("Vies : " + partie.getNbViesPacman() + " / " + PartiePacman.NB_VIES_PACMAN));
            carte.add(Theme.creerTexte("Pac-gommes mangées : " + partie.getNbGommesPrises() + " / " + partie.getNbGommesTotal()));
            carte.add(Theme.creerTexte("Attrapé : " + partie.getNbPacmanTouche() + " fois"));
            if (partie.estEnBonus()) {
                carte.add(Theme.creerLabel("BONUS : rejoue (1 à 3 cases) !", Theme.POLICE_TEXTE_GRAS, Theme.EVENEMENT));
            }
        } else if (partie.estMange(joueur)) {
            carte.add(Theme.creerTexteDiscret("Mangé : revient à la prochaine manche"));
        }
        carte.add(Theme.creerTexte("Déplacements : " + joueur.getNbDeplacements()));
    }

    @Override
    protected String texteAide() {
        return "Pac-Man avance de 2 cases (il peut tourner) et doit manger les 4 pac-gommes.<br>"
                + "Sur une pac-gomme, il rejoue jusqu'à 3 cases et peut manger un fantôme.<br>"
                + "Un fantôme avance d'1 case, de 2 s'il voit Pac-Man en ligne droite.<br>"
                + "Cliquez sur une case marquée d'un point vert.";
    }

    @Override
    protected boolean modeAvecMurs() {
        return false;
    }
}
