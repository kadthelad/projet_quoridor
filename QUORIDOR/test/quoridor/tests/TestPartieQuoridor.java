package quoridor.tests;

import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Parametres;
import quoridor.model.jeu.PartieQuoridor;
import quoridor.model.jeu.Plateau;
import quoridor.utils.Math.Sommet;

import java.util.List;

import static quoridor.tests.Verif.*;

/** Petits tests des règles du mode classique (C1 à C5, D1) et des paramètres. */
public class TestPartieQuoridor {

    public static void lancer() {
        testParametres();
        testDepart();
        testDeplacements();
        testSauts();
        testMurs();
        testVictoire();
        testQuatreJoueurs();
    }

    private static PartieQuoridor nouvellePartie() {
        PartieQuoridor partie = new PartieQuoridor(new Parametres());
        partie.commencerPartie();
        return partie;
    }

    private static void testParametres() {
        titre("Paramètres");
        verifierErreur(() -> new Parametres(Parametres.ModeDeJeu.CLASSIQUE, 10, 2, 10, 0), "taille 10 refusée");
        verifierErreur(() -> new Parametres(Parametres.ModeDeJeu.CLASSIQUE, 9, 3, 10, 0), "3 joueurs refusés");
        verifierErreur(() -> new Parametres(Parametres.ModeDeJeu.CLASSIQUE, 9, 2, 7, 0), "7 murs refusés");
        verifierErreur(() -> new Parametres(Parametres.ModeDeJeu.CLASSIQUE, 9, 4, 10, 1), "ordinateur à 4 joueurs refusé");
        verifierErreur(() -> new Parametres(Parametres.ModeDeJeu.PAC_MAN, 9, 2, 10, 1), "ordinateur classique en Pac-Man refusé");
        verifierErreur(() -> new Parametres(null, 9, 2, 10, 0), "mode null refusé");
        Parametres defaut = new Parametres();
        verifier(defaut.getTaillePlateau() == 9 && defaut.getNbMurs() == 10 && defaut.getNbJoueurs() == 2,
                "valeurs par défaut = règles officielles");
    }

    private static void testDepart() {
        titre("Départ d'une partie à 2 joueurs");
        PartieQuoridor partie = nouvellePartie();
        Plateau p = partie.getPlateau();
        Joueur j1 = partie.getJoueurs().get(0);
        Joueur j2 = partie.getJoueurs().get(1);

        verifierEgal(p.sommet(0, 4), j1.getPosition(), "joueur 1 au milieu du haut");
        verifierEgal(p.sommet(8, 4), j2.getPosition(), "joueur 2 au milieu du bas");
        verifierEgal(9, j1.getSommetsVictoire().size(), "9 cases de victoire");
        verifier(j1.getSommetsVictoire().contains(p.sommet(8, 0)), "le joueur 1 doit atteindre la ligne du bas");
        verifier(j1 == partie.getJoueurCourant(), "le joueur 1 commence");
        verifierEgal(10, j1.getNbMurs(), "10 murs chacun");
    }

    private static void testDeplacements() {
        titre("Déplacements (C4)");
        PartieQuoridor partie = nouvellePartie();
        Plateau p = partie.getPlateau();
        Joueur j1 = partie.getJoueurs().get(0);

        verifierEgal(3, partie.destinationsPossibles(j1).size(), "3 cases possibles au départ (gauche, droite, bas)");
        verifier(partie.raisonDeplacementImpossible(p.sommet(2, 4).getId()) != null, "avancer de 2 cases est refusé avec une raison");
        verifier(!partie.deplacerPion(p.sommet(2, 4).getId()), "deplacerPion refuse ce déplacement");
        verifier(j1 == partie.getJoueurCourant(), "après un refus, c'est toujours au même joueur");
        verifier(!partie.deplacerPion(-5), "case inexistante refusée sans planter");

        verifier(partie.deplacerPion(p.sommet(1, 4).getId()), "avancer d'une case est accepté");
        verifierEgal(1, j1.getNbDeplacements(), "le déplacement est compté");
        verifier(partie.getJoueurs().get(1) == partie.getJoueurCourant(), "le tour passe au joueur 2");

        // Un mur empêche de passer (C4 niveau 2)
        Joueur j2 = partie.getJoueurs().get(1);
        partie.poserMur(7, 3, true);   // le joueur 2 se bloque lui-même vers le haut : coupe (7,4)-(8,4)
        verifier(!partie.destinationsPossibles(j2).contains(p.sommet(7, 4)), "on ne traverse pas un mur");

        partie.passerTour();
        verifier(j2 == partie.getJoueurCourant(), "passerTour donne la main au joueur suivant");
    }

    private static void testSauts() {
        titre("Sauts (C4 niveau 3)");
        PartieQuoridor partie = nouvellePartie();
        Plateau p = partie.getPlateau();
        Joueur j1 = partie.getJoueurs().get(0);
        Joueur j2 = partie.getJoueurs().get(1);
        j1.replacer(p.sommet(4, 4));
        j2.replacer(p.sommet(5, 4));

        List<Sommet> destinations = partie.destinationsPossibles(j1);
        verifier(destinations.contains(p.sommet(6, 4)), "saut en ligne droite par-dessus l'adversaire");
        verifier(!destinations.contains(p.sommet(5, 4)), "pas de déplacement sur l'adversaire");

        p.poserMur(5, 4, true, null);   // mur juste derrière l'adversaire
        destinations = partie.destinationsPossibles(j1);
        verifier(!destinations.contains(p.sommet(6, 4)), "pas de saut droit avec un mur derrière");
        verifier(destinations.contains(p.sommet(5, 3)) && destinations.contains(p.sommet(5, 5)),
                "saut en diagonale à gauche et à droite de l'adversaire");
    }

    private static void testMurs() {
        titre("Murs (C3)");
        PartieQuoridor partie = nouvellePartie();
        Joueur j1 = partie.getJoueurs().get(0);
        Joueur j2 = partie.getJoueurs().get(1);

        verifier(partie.poserMur(3, 3, true), "le joueur 1 pose un mur");
        verifierEgal(9, j1.getNbMurs(), "il lui reste 9 murs");
        verifierEgal(1, j1.getNbMursPoses(), "il a posé 1 mur");
        verifier(partie.dernierCoupEtaitUnMur(), "le dernier coup est un mur");
        verifier(partie.raisonMurImpossible(3, 3, true) != null, "le joueur 2 ne peut pas poser au même endroit");
        verifier(!partie.poserMur(3, 4, true), "ni le chevaucher");

        // Enfermer le joueur 1 dans le coin (0,0)-(1,0) est interdit (C3 niveau 3)
        j1.replacer(partie.getPlateau().sommet(0, 0));
        verifier(partie.poserMur(0, 0, false), "le joueur 2 pose un mur à droite du coin (il reste un chemin)");
        verifier(partie.raisonMurImpossible(1, 0, true) != null, "le mur qui fermerait le coin est refusé");
        verifier(!partie.poserMur(1, 0, true), "poserMur refuse aussi ce mur");
        verifier(j1 == partie.getJoueurCourant(), "c'est toujours au joueur 1 (le mur refusé ne compte pas)");

        // Plus de murs : refus avec une raison (le joueur 1 pose ses 8 murs, le joueur 2 fait des pas de côté)
        PartieQuoridor partie2 = new PartieQuoridor(new Parametres(Parametres.ModeDeJeu.CLASSIQUE, 9, 2, 8, 0));
        partie2.commencerPartie();
        Joueur premier = partie2.getJoueurs().get(0);
        int[][] murs = { {3, 0}, {3, 2}, {3, 4}, {3, 6}, {5, 1}, {5, 3}, {5, 5}, {5, 7} };   // laissent un chemin en zigzag
        for (int k = 0; k < murs.length; k++) {
            partie2.poserMur(murs[k][0], murs[k][1], true);
            int colonne = (k % 2 == 0) ? 3 : 4;
            partie2.deplacerPion(partie2.getPlateau().sommet(8, colonne).getId());
        }
        verifierEgal(0, premier.getNbMurs(), "le joueur 1 a posé ses 8 murs");
        verifier(partie2.raisonMurImpossible(0, 0, true) != null, "plus de mur à poser : refus expliqué");
        verifierErreur(premier::consommerMur, "consommer un mur en trop lève une erreur");
    }

    private static void testVictoire() {
        titre("Fin de partie (C5)");
        PartieQuoridor partie = nouvellePartie();
        Espion espion = new Espion();
        partie.addObserver(espion);
        Plateau p = partie.getPlateau();
        Joueur j1 = partie.getJoueurs().get(0);

        j1.replacer(p.sommet(7, 0));
        verifier(partie.deplacerPion(p.sommet(8, 0).getId()), "le joueur 1 atteint la dernière ligne");
        verifier(partie.estTerminee(), "la partie est terminée");
        verifierEgal("Joueur 1", espion.vainqueur, "la vue est prévenue du vainqueur");
        verifier(!partie.deplacerPion(p.sommet(8, 1).getId()), "plus aucun coup après la fin");
    }

    private static void testQuatreJoueurs() {
        titre("4 joueurs (D1)");
        PartieQuoridor partie = new PartieQuoridor(new Parametres(Parametres.ModeDeJeu.CLASSIQUE, 11, 4, 8, 0));
        Plateau p = partie.getPlateau();
        List<Joueur> joueurs = partie.getJoueurs();

        verifierEgal(4, joueurs.size(), "4 joueurs");
        verifierEgal(p.sommet(5, 0), joueurs.get(2).getPosition(), "le joueur 3 part de la gauche");
        verifierEgal(p.sommet(5, 10), joueurs.get(3).getPosition(), "le joueur 4 part de la droite");
        verifier(joueurs.get(2).getSommetsVictoire().contains(p.sommet(0, 10)), "le joueur 3 doit atteindre la colonne de droite");
        verifierEgal(11, joueurs.get(3).getSommetsVictoire().size(), "11 cases de victoire en 11x11");
        verifierEgal(8, joueurs.get(1).getNbMurs(), "8 murs chacun");
    }
}
