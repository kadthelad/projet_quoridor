package quoridor.tests;

import quoridor.model.jeu.*;
import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.List;

import static quoridor.tests.Verif.*;

/** Petits tests des stratégies de l'ordinateur (E1, E2, E3) et de la sécurité "l'ordinateur passe son tour". */
public class TestOrdinateur {

    public static void lancer() {
        testChaqueNiveauJoueUnCoup();
        testDifficile();
        testImitation();
        testOrdinateurBloque();
        testPartiesCompletes();
    }

    private static PartieQuoridor partieContre(Parametres.NiveauOrdinateur niveau) {
        PartieQuoridor partie = new PartieQuoridor(
                new Parametres(Parametres.ModeDeJeu.CLASSIQUE, 9, 2, 10, 1, niveau, false, true));
        partie.commencerPartie();
        return partie;
    }

    private static int distance(Partie partie, Joueur joueur) {
        return partie.getPlateau().getM_graphe().distanceVersListe(joueur.getPosition(), joueur.getSommetsVictoire());
    }

    private static void testChaqueNiveauJoueUnCoup() {
        titre("Chaque niveau d'ordinateur joue un coup valide");
        for (Parametres.NiveauOrdinateur niveau : Parametres.NiveauOrdinateur.values()) {
            PartieQuoridor partie = partieContre(niveau);
            Joueur humain = partie.getJoueurs().get(0);
            Joueur ordinateur = partie.getJoueurs().get(1);
            verifier(ordinateur.estOrdinateur() && !humain.estOrdinateur(), niveau + " : le joueur 2 est l'ordinateur");

            partie.deplacerPion(partie.getPlateau().sommet(1, 4).getId());
            int toursAvant = partie.getNbTours();
            partie.jouerTourOrdinateur();
            verifierEgal(toursAvant + 1, partie.getNbTours(), niveau + " : l'ordinateur a joué un coup");
            verifier(humain == partie.getJoueurCourant(), niveau + " : c'est de nouveau à l'humain");

            partie.jouerTourOrdinateur();   // pas son tour : ne doit rien faire
            verifierEgal(toursAvant + 1, partie.getNbTours(), niveau + " : l'ordinateur ne joue pas à la place de l'humain");
        }
    }

    private static void testDifficile() {
        titre("Ordinateur difficile (plus court chemin + meilleur mur)");
        PartieQuoridor partie = partieContre(Parametres.NiveauOrdinateur.DIFFICILE);
        Plateau p = partie.getPlateau();
        Joueur humain = partie.getJoueurs().get(0);
        Joueur ordinateur = partie.getJoueurs().get(1);

        // L'humain fait un pas de côté : il n'est pas en avance, l'ordinateur avance sur le plus court chemin
        partie.deplacerPion(p.sommet(0, 3).getId());
        int avant = distance(partie, ordinateur);
        partie.jouerTourOrdinateur();
        verifierEgal(avant - 1, distance(partie, ordinateur), "l'ordinateur s'est rapproché de son but d'une case");
        verifierEgal(0, ordinateur.getNbMursPoses(), "sans danger, il garde ses murs");

        // L'humain est à une case de gagner : l'ordinateur doit le ralentir avec un mur
        humain.replacer(p.sommet(7, 0));
        partie.deplacerPion(p.sommet(7, 1).getId());
        int distanceHumainAvant = distance(partie, humain);
        partie.jouerTourOrdinateur();
        verifierEgal(1, ordinateur.getNbMursPoses(), "l'ordinateur pose un mur quand l'humain va gagner");
        verifier(distance(partie, humain) > distanceHumainAvant, "ce mur rallonge le chemin de l'humain");
    }

    private static void testImitation() {
        titre("Ordinateur imitateur (E1 niveau 2)");
        PartieQuoridor partie = partieContre(Parametres.NiveauOrdinateur.IMITATION);
        Joueur ordinateur = partie.getJoueurs().get(1);

        partie.poserMur(4, 4, true);              // l'humain pose un mur...
        partie.jouerTourOrdinateur();
        verifierEgal(1, ordinateur.getNbMursPoses(), "...l'ordinateur pose aussi un mur");

        Sommet positionAvant = ordinateur.getPosition();
        List<Sommet> destinations = partie.destinationsPossibles(partie.getJoueurCourant());
        partie.deplacerPion(destinations.get(0).getId());   // l'humain se déplace...
        partie.jouerTourOrdinateur();
        verifierEgal(1, ordinateur.getNbMursPoses(), "...l'ordinateur ne pose pas de nouveau mur");
        verifier(!positionAvant.equals(ordinateur.getPosition()), "...il se déplace lui aussi");
    }

    /** Partie de test : le joueur 2 est un ordinateur qui ne fait jamais rien. */
    private static class PartieOrdinateurParesseux extends PartieQuoridor {
        PartieOrdinateurParesseux() {
            super(new Parametres());
            Joueur ancien = m_joueurs.get(1);
            m_joueurs.set(1, new JoueurOrdinateur(1, "Paresseux", ancien.getPosition(),
                    new java.util.ArrayList<>(ancien.getSommetsVictoire()), 10, (partie, joueur) -> { }));
        }
    }

    private static void testOrdinateurBloque() {
        titre("Sécurité : un ordinateur qui ne joue rien passe son tour");
        PartieOrdinateurParesseux partie = new PartieOrdinateurParesseux();
        Espion espion = new Espion();
        partie.addObserver(espion);
        partie.commencerPartie();
        partie.deplacerPion(partie.getPlateau().sommet(1, 4).getId());

        partie.jouerTourOrdinateur();
        verifier(partie.getJoueurs().get(0) == partie.getJoueurCourant(), "le tour revient à l'humain (pas de blocage)");
        verifierEgal(1, espion.nbEvenements, "la vue est prévenue que l'ordinateur a passé son tour");
    }

    private static void testPartiesCompletes() {
        titre("Parties complètes contre chaque niveau (elles doivent se terminer)");
        for (Parametres.NiveauOrdinateur niveau : Parametres.NiveauOrdinateur.values()) {
            for (int taille : new int[]{9, 11}) {
                int terminees = 0;
                for (int k = 0; k < 5; k++) {
                    PartieQuoridor partie = new PartieQuoridor(
                            new Parametres(Parametres.ModeDeJeu.CLASSIQUE, taille, 2, 10, 1, niveau, false, true));
                    partie.commencerPartie();
                    int coups = 0;
                    while (!partie.estTerminee() && coups < 3000) {
                        if (partie.getJoueurCourant().estOrdinateur()) {
                            partie.jouerTourOrdinateur();
                        } else {
                            jouerCommeUnHumainPresse(partie);
                        }
                        coups++;
                    }
                    if (partie.estTerminee()) terminees++;
                }
                verifierEgal(5, terminees, niveau + " en " + taille + "x" + taille + " : 5 parties sur 5 terminées");
            }
        }
    }

    /** "Humain" simulé : avance sur le plus court chemin, et pose parfois un mur au hasard. */
    private static void jouerCommeUnHumainPresse(Partie partie) {
        Joueur joueur = partie.getJoueurCourant();
        Graphe graphe = partie.getPlateau().getM_graphe();
        if (joueur.peutPoserMur() && partie.getNbTours() % 5 == 0) {
            int taille = partie.getPlateau().getTaille();
            for (int essai = 0; essai < 20; essai++) {
                int l = (essai * 7 + partie.getNbTours()) % (taille - 1);
                int c = (essai * 3) % (taille - 1);
                if (partie.poserMur(l, c, essai % 2 == 0)) return;
            }
        }
        Sommet meilleure = null;
        int meilleureDistance = Integer.MAX_VALUE;
        for (Sommet s : partie.destinationsPossibles(joueur)) {
            int d = graphe.distanceVersListe(s, joueur.getSommetsVictoire());
            if (d >= 0 && d < meilleureDistance) {
                meilleureDistance = d;
                meilleure = s;
            }
        }
        if (meilleure == null) partie.passerTour();
        else partie.deplacerPion(meilleure.getId());
    }
}
