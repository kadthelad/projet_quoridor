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
        m_vue_plateau.utiliserStylePacman();
    }

    private PartiePacman partiePacman() { return (PartiePacman) getPartie(); }

    @Override
    protected void dessinerPions(Graphics2D g) {
        if (getPartie() == null) return;
        PartiePacman partie = partiePacman();
        Joueur courant = partie.estTerminee() ? null : partie.getJoueurCourant();
        dessinerElementsPacman(m_vue_plateau, g, partie, courant);
    }

    /** Pac-gommes, fantômes non mangés et Pac-Man. Statique : l'écran de placement des murs s'en sert aussi. */
    public static void dessinerElementsPacman(PanneauPlateau vue, Graphics2D g, PartiePacman partie, Joueur actif) {
        for (Sommet gomme : partie.getPositionsPacGommes()) {
            vue.dessinerImage(g, Theme.image(Theme.IMAGE_PAC_GOMME), gomme, 1.0, Theme.PAC_GOMME);
        }
        for (Joueur fantome : partie.getFantomes()) {
            if (partie.estMange(fantome)) continue;
            if (fantome == actif) vue.dessinerHalo(g, fantome.getPosition());
            // Pendant le bonus de Pac-Man, les fantômes peuvent être mangés : on les montre "faibles"
            String image = partie.estEnBonus() ? Theme.IMAGE_FANTOME_FAIBLE : Theme.IMAGES_FANTOMES[(fantome.getId() - 1) % Theme.IMAGES_FANTOMES.length];
            vue.dessinerImage(g, Theme.image(image), fantome.getPosition(), Theme.TAILLE_PION, couleurFantome(fantome));
        }
        Joueur pacman = partie.getPacman();
        if (pacman == actif) vue.dessinerHalo(g, pacman.getPosition());
        vue.dessinerImage(g, Theme.image(Theme.IMAGE_PACMAN), pacman.getPosition(), Theme.TAILLE_PION, Theme.PACMAN);
    }

    private static Color couleurFantome(Joueur fantome) {
        return Theme.COULEURS_FANTOMES[(fantome.getId() - 1) % Theme.COULEURS_FANTOMES.length];
    }

    @Override
    protected Color couleurJoueur(Joueur joueur) {
        if (joueur.getId() == 0) return Theme.PACMAN;
        return couleurFantome(joueur);
    }

    @Override
    protected void completerCarte(JPanel carte, Joueur joueur) {
        PartiePacman partie = partiePacman();
        if (joueur == partie.getPacman()) {
            carte.add(Theme.creerTexte("Vies : " + partie.getNbViesPacman() + " / " + PartiePacman.NB_VIES_PACMAN));
            carte.add(Theme.creerTexte("Pac-gommes mangées : " + partie.getNbGommesPrises() + " / " + partie.getNbGommesTotal()));
            carte.add(Theme.creerTexte("Attrapé : " + partie.getNbPacmanTouche() + " fois"));
            if (partie.estEnBonus()) {
                carte.add(Theme.creerLabel("BONUS : rejoue (1 à 3 cases) !", Theme.POLICE_TEXTE_GRAS, Theme.TEXTE_BONUS));
            }
        } else if (partie.estMange(joueur)) {
            carte.add(Theme.creerTexteDiscret("Mangé : revient à la prochaine manche"));
        }
        carte.add(Theme.creerTexte("Déplacements : " + joueur.getNbDeplacements()));
    }

    @Override
    protected boolean modeAvecMurs() {
        return false;
    }
}
