package quoridor.tests;

import quoridor.model.jeu.*;
import quoridor.utils.Math.Sommet;

import java.util.List;

import static quoridor.tests.Verif.*;

/**
 * Petits tests du mode Pac-Man (F1 à F6).
 * Ici tout le monde est "humain" : le test choisit lui-même chaque coup.
 * Ordre de jeu : Pac-Man, Blinky (bas), Pinky (droite), Inky (gauche), Clyde (haut).
 */
public class TestPartiePacman {

    public static void lancer() {
        testMiseEnPlace();
        testPlacementDesMurs();
        testDeplacementPacman();
        testFantomes();
        testPacGommeEtBonus();
        testPacmanAttrape();
        testVictoires();
        testParties();
    }

    private static PartiePacman nouvellePartie() {
        PartiePacman partie = new PartiePacman(
                new Parametres(Parametres.ModeDeJeu.PAC_MAN, 9, 2, 10, 0, Parametres.NiveauOrdinateur.DIFFICILE, false, false));
        partie.commencerPartie();
        return partie;
    }

    private static Joueur fantome(PartiePacman partie, String nom) {
        for (Joueur f : partie.getFantomes()) {
            if (f.getNom().equals(nom)) return f;
        }
        throw new IllegalStateException("Pas de fantôme " + nom);
    }

    private static void testMiseEnPlace() {
        titre("Pac-Man : mise en place (figure A des règles)");
        PartiePacman partie = nouvellePartie();
        Plateau p = partie.getPlateau();

        verifierEgal(PartiePacman.NB_MURS_PACMAN, partie.getNbMursPlaces(), "6 murs");
        verifier(p.murVerticalPresent(1, 4) && p.murHorizontalPresent(7, 2), "murs aux places des règles");
        verifierEgal(4, partie.getPositionsPacGommes().size(), "4 pac-gommes");
        verifier(partie.estPacGomme(p.sommet(1, 1)) && partie.estPacGomme(p.sommet(7, 7)), "pac-gommes près des coins");
        verifierEgal(p.sommet(4, 4), partie.getPacman().getPosition(), "Pac-Man au centre");
        verifierEgal(4, partie.getFantomes().size(), "4 fantômes");
        verifierEgal(p.sommet(0, 4), fantome(partie, "Clyde").getPosition(), "Clyde en haut");
        verifierEgal(3, partie.getNbViesPacman(), "3 vies");
        verifier(partie.getPacman() == partie.getJoueurCourant(), "Pac-Man joue en premier");
        verifier(partie.raisonMurImpossible(0, 0, true) != null, "on ne pose pas de mur pendant une partie Pac-Man");
    }

    private static void testPlacementDesMurs() {
        titre("Pac-Man : placement des murs (F1)");
        PartiePacman partie = new PartiePacman(new Parametres(Parametres.ModeDeJeu.PAC_MAN, 11, 2, 10, 0));

        partie.placerMursAleatoires();
        verifierEgal(6, partie.getNbMursPlaces(), "placement aléatoire : 6 murs");
        verifier(partie.getPlateau().getM_graphe().estConnexe(), "placement aléatoire : aucune zone fermée");

        partie.viderMurs();
        verifierEgal(0, partie.getNbMursPlaces(), "placement manuel : on part de 0 mur");
        verifier(partie.poserMurInitial(0, 0, false), "ajout manuel d'un mur");
        verifier(partie.raisonMurInitialImpossible(1, 0, true) != null, "un mur qui fermerait le coin est refusé");
        verifier(partie.retirerMurInitial(0, 0, false), "on peut enlever un mur");
        for (int i = 0; i < 6; i++) partie.poserMurInitial(i, 4, true);
        verifierEgal(6, partie.getNbMursPlaces(), "6 murs posés à la main");
        verifier(!partie.poserMurInitial(9, 0, true), "un 7e mur est refusé");

        partie.commencerPartie();
        verifier(!partie.retirerMurInitial(0, 4, true), "les murs ne bougent plus une fois la partie commencée");
    }

    private static void testDeplacementPacman() {
        titre("Pac-Man : déplacement de 2 cases (F2 niveau 1)");
        PartiePacman partie = nouvellePartie();
        Plateau p = partie.getPlateau();
        Joueur pacman = partie.getPacman();

        List<Sommet> destinations = partie.destinationsPossibles(pacman);
        boolean toutesADeux = !destinations.isEmpty();
        for (Sommet s : destinations) {
            int d = p.getM_graphe().plusCourtChemin(pacman.getPosition(), s).size() - 1;
            if (d != 2) toutesADeux = false;
        }
        verifier(toutesADeux, "depuis le centre, toutes les cases possibles sont à 2 cases");
        verifier(!partie.deplacerPion(p.sommet(3, 4).getId()), "avancer d'une seule case est refusé");

        pacman.replacer(p.sommet(1, 2));   // à côté de la pac-gomme (1,1)
        destinations = partie.destinationsPossibles(pacman);
        verifier(destinations.contains(p.sommet(1, 1)), "Pac-Man peut s'arrêter sur la pac-gomme voisine");
        verifier(!destinations.contains(p.sommet(1, 0)), "il ne traverse pas une pac-gomme");
    }

    private static void testFantomes() {
        titre("Pac-Man : fantômes (F3)");
        PartiePacman partie = nouvellePartie();
        Plateau p = partie.getPlateau();
        Joueur clyde = fantome(partie, "Clyde");
        Joueur pinky = fantome(partie, "Pinky");

        verifier(partie.ligneDeMireSurPacman(fantome(partie, "Inky")), "Inky voit Pac-Man sur la même ligne");
        partie.getPacman().replacer(p.sommet(1, 3));
        pinky.replacer(p.sommet(1, 6));
        verifier(!partie.ligneDeMireSurPacman(pinky), "un mur bloque la vue");

        clyde.replacer(p.sommet(1, 2));   // à côté de la pac-gomme (1,1), Pac-Man pas en vue
        partie.getPacman().replacer(p.sommet(5, 6));
        List<Sommet> destinations = partie.destinationsPossibles(clyde);
        verifierEgal(3, destinations.size(), "un fantôme normal avance d'une case (3 cases possibles ici)");
        verifier(!destinations.contains(p.sommet(1, 1)), "un fantôme ne s'arrête pas sur une pac-gomme");

        clyde.replacer(p.sommet(5, 2));   // même ligne que Pac-Man, aucun mur entre eux
        destinations = partie.destinationsPossibles(clyde);
        verifier(destinations.contains(p.sommet(5, 4)), "fantôme frénétique : il peut avancer de 2 cases");
    }

    private static void testPacGommeEtBonus() {
        titre("Pac-Man : pac-gomme, bonus et fantôme mangé (F2 niveau 2, F4)");
        PartiePacman partie = nouvellePartie();
        Espion espion = new Espion();
        partie.addObserver(espion);
        Plateau p = partie.getPlateau();
        Joueur pacman = partie.getPacman();
        Joueur inky = fantome(partie, "Inky");

        pacman.replacer(p.sommet(1, 3));
        verifier(partie.deplacerPion(p.sommet(1, 1).getId()), "Pac-Man va sur la pac-gomme (1,1)");
        verifierEgal(1, partie.getNbGommesPrises(), "il l'a mangée");
        verifier(!partie.estPacGomme(p.sommet(1, 1)), "elle a disparu du plateau");
        verifier(partie.estEnBonus() && pacman == partie.getJoueurCourant(), "bonus : Pac-Man rejoue tout de suite");

        inky.replacer(p.sommet(2, 2));   // à 2 cases : à portée du bonus (3 cases)
        verifier(partie.destinationsPossibles(pacman).contains(p.sommet(2, 2)), "pendant le bonus, il peut aller sur un fantôme");
        verifier(partie.deplacerPion(p.sommet(2, 2).getId()), "Pac-Man mange Inky");
        verifier(partie.estMange(inky), "Inky est éliminé");
        verifier(!partie.estEnBonus(), "le bonus est fini");
        verifier(espion.nbEvenements >= 2, "la vue est prévenue (pac-gomme puis fantôme mangé)");

        // Inky ne joue plus pendant cette manche : Blinky, Pinky, puis directement Clyde
        verifierEgal("Blinky", partie.getJoueurCourant().getNom(), "après Pac-Man vient Blinky");
        jouerUnCoup(partie);
        jouerUnCoup(partie);
        verifierEgal("Clyde", partie.getJoueurCourant().getNom(), "Inky (mangé) passe son tour");
    }

    private static void testPacmanAttrape() {
        titre("Pac-Man attrapé (F5 niveau 2)");
        PartiePacman partie = nouvellePartie();
        Plateau p = partie.getPlateau();
        Joueur pacman = partie.getPacman();
        Joueur blinky = fantome(partie, "Blinky");
        partie.getPositionsPacGommes().remove(p.sommet(7, 7));   // une gomme déjà mangée avant

        verifier(partie.deplacerPion(p.sommet(4, 2).getId()), "Pac-Man va en (4,2)");
        blinky.replacer(p.sommet(5, 2));
        verifier(partie.deplacerPion(p.sommet(4, 2).getId()), "Blinky arrive sur Pac-Man");
        verifierEgal(2, partie.getNbViesPacman(), "Pac-Man perd une vie");
        verifierEgal(1, partie.getNbPacmanTouche(), "score des fantômes : 1");
        verifierEgal(p.sommet(4, 4), pacman.getPosition(), "Pac-Man revient au centre");
        verifierEgal(p.sommet(8, 4), blinky.getPosition(), "Blinky revient à son départ");
        verifierEgal(3, partie.getPositionsPacGommes().size(), "les pac-gommes déjà mangées ne reviennent pas");
        verifier(pacman == partie.getJoueurCourant(), "la manche suivante commence par Pac-Man");
    }

    private static void testVictoires() {
        titre("Fin de partie Pac-Man (F6 niveau 2)");
        PartiePacman partie = nouvellePartie();
        Espion espion = new Espion();
        partie.addObserver(espion);
        Plateau p = partie.getPlateau();
        partie.getPositionsPacGommes().remove(p.sommet(1, 7));
        partie.getPositionsPacGommes().remove(p.sommet(7, 1));
        partie.getPositionsPacGommes().remove(p.sommet(7, 7));
        partie.getPacman().replacer(p.sommet(1, 3));
        partie.deplacerPion(p.sommet(1, 1).getId());
        verifier(partie.estTerminee(), "dernière pac-gomme mangée : fin de partie");
        verifierEgal("Pac-Man", espion.vainqueur, "Pac-Man gagne");

        PartiePacman partie2 = nouvellePartie();
        Espion espion2 = new Espion();
        partie2.addObserver(espion2);
        Joueur blinky = fantome(partie2, "Blinky");
        for (int vie = 0; vie < 3; vie++) {
            partie2.deplacerPion(partie2.getPlateau().sommet(4, 2).getId());
            blinky.replacer(partie2.getPlateau().sommet(5, 2));
            partie2.deplacerPion(partie2.getPlateau().sommet(4, 2).getId());
        }
        verifier(partie2.estTerminee(), "Pac-Man attrapé 3 fois : fin de partie");
        verifierEgal("Les fantômes", espion2.vainqueur, "les fantômes gagnent");
    }

    private static void testParties() {
        titre("Parties Pac-Man ordinateur contre ordinateur (elles doivent se terminer)");
        int terminees = 0;
        for (int k = 0; k < 10; k++) {
            PartiePacman partie = new PartiePacman(new Parametres(Parametres.ModeDeJeu.PAC_MAN, k % 2 == 0 ? 9 : 11,
                    2, 10, 0, Parametres.NiveauOrdinateur.DIFFICILE, true, true));
            partie.commencerPartie();
            for (int coups = 0; coups < 3000 && !partie.estTerminee(); coups++) {
                partie.jouerTourOrdinateur();
            }
            if (partie.estTerminee()) terminees++;
        }
        verifierEgal(10, terminees, "10 parties sur 10 terminées");
    }

    /** Joue le premier coup possible du joueur courant. */
    private static void jouerUnCoup(Partie partie) {
        List<Sommet> destinations = partie.destinationsPossibles(partie.getJoueurCourant());
        if (destinations.isEmpty()) partie.passerTour();
        else partie.deplacerPion(destinations.get(0).getId());
    }
}
