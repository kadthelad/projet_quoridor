package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;
import quoridor.model.jeu.PartiePacman;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;

/** Fin de partie (G4) : vainqueur, scores, et choix de rejouer, changer les paramètres ou revenir au menu. */
public class EcranFinDePartie extends JPanel {

    public EcranFinDePartie(QuoridorController controller, String vainqueur, Partie partie) {
        Theme.stylerEcran(this);
        setLayout(new GridBagLayout());   // sans contrainte : la carte reste centrée

        JPanel carte = Theme.creerCarte();
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDURE_CARTE, 1),
                BorderFactory.createEmptyBorder(30, 50, 30, 50)));

        ajouterCentre(carte, Theme.creerTexteDiscret("Partie terminée"));
        carte.add(Box.createVerticalStrut(8));
        ajouterCentre(carte, Theme.creerLabel(vainqueur + " gagne !", Theme.POLICE_TITRE, Theme.ACCENT));
        carte.add(Box.createVerticalStrut(20));

        if (partie instanceof PartiePacman pacman) {
            ajouterCentre(carte, Theme.creerTexte("Score de Pac-Man : " + pacman.getNbGommesPrises() + " / "
                    + pacman.getNbGommesTotal() + " pac-gommes mangées"));
            ajouterCentre(carte, Theme.creerTexte("Score des fantômes : Pac-Man attrapé "
                    + pacman.getNbPacmanTouche() + " fois"));
            ajouterCentre(carte, Theme.creerTexteDiscret(niveauPacman(pacman.getNbGommesPrises())));
        } else if (partie != null) {
            for (Joueur j : partie.getJoueurs()) {
                int murs = j.getNbMursPoses();
                ajouterCentre(carte, Theme.creerTexte(j.getNom() + " : " + j.getNbDeplacements()
                        + " déplacements, " + murs + (murs > 1 ? " murs posés" : " mur posé")));
            }
        }
        carte.add(Box.createVerticalStrut(28));

        JButton boutonRejouer = Theme.creerBoutonPrincipal("Rejouer (mêmes paramètres)");
        boutonRejouer.addActionListener(e -> controller.recommencer());
        JButton boutonParametres = Theme.creerBouton("Changer les paramètres");
        boutonParametres.addActionListener(e -> controller.afficherParametres());
        JButton boutonMenu = Theme.creerBouton("Menu principal");
        boutonMenu.addActionListener(e -> controller.retourMenu());

        ajouterCentre(carte, boutonRejouer);
        carte.add(Box.createVerticalStrut(10));
        ajouterCentre(carte, boutonParametres);
        carte.add(Box.createVerticalStrut(10));
        ajouterCentre(carte, boutonMenu);

        add(carte);
    }

    private static void ajouterCentre(JPanel carte, JComponent composant) {
        composant.setAlignmentX(Component.CENTER_ALIGNMENT);
        carte.add(composant);
    }

    /** Les niveaux de Pac-Man des règles du jeu, selon le nombre de pac-gommes mangées. */
    private static String niveauPacman(int nbGommes) {
        switch (nbGommes) {
            case 0:  return "Niveau : Pac-Man reste sur sa faim (aucune pac-gomme).";
            case 1:  return "Niveau : Pac-Man débutant.";
            case 2:  return "Niveau : Pac-Man prometteur.";
            case 3:  return "Niveau : Pac-Man confirmé.";
            default: return "Niveau : Pac-Man d'élite !";
        }
    }
}
