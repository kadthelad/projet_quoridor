package quoridor.tests;

import quoridor.utils.Math.Arete;
import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static quoridor.tests.Verif.*;

/** Petits tests du package utils.Math (Sommet, Arete, Graphe). */
public class TestGraphe {

    public static void lancer() {
        titre("Graphe");
        Graphe g = Graphe.creerGrille(3);   // cases 0 1 2 / 3 4 5 / 6 7 8

        verifierEgal(9, g.getSommets().size(), "une grille 3x3 a 9 sommets");
        verifierEgal(12, g.getAretes().size(), "une grille 3x3 a 12 arêtes");
        verifierEgal(2, g.degre(new Sommet(0)), "un coin a 2 voisins");
        verifierEgal(4, g.degre(new Sommet(4)), "le centre a 4 voisins");
        verifierEgal(5, g.plusCourtChemin(new Sommet(0), new Sommet(8)).size(), "chemin 0 -> 8 : 5 cases");
        verifierEgal(2, g.distanceVersListe(new Sommet(0), List.of(new Sommet(2), new Sommet(6))),
                "distance de 0 à la plus proche de {2, 6}");
        verifier(g.estConnexe(), "la grille complète est connexe");

        verifier(g.supprimerArete(new Sommet(0), new Sommet(1)), "on peut supprimer l'arête 0-1");
        verifier(!g.existeArete(new Sommet(1), new Sommet(0)), "l'arête 0-1 n'existe plus (dans les deux sens)");
        verifier(!g.supprimerArete(new Sommet(0), new Sommet(1)), "on ne supprime pas deux fois la même arête");

        g.supprimerArete(new Sommet(0), new Sommet(3));   // la case 0 est maintenant isolée
        verifier(!g.existeChemin(new Sommet(0), new Sommet(8)), "plus de chemin depuis une case isolée");
        verifier(!g.estConnexe(), "le graphe n'est plus connexe");
        verifierEgal(-1, g.distanceVersListe(new Sommet(0), List.of(new Sommet(8))), "distance -1 s'il n'y a pas de chemin");

        verifierErreur(() -> Graphe.creerGrille(1), "une grille 1x1 est refusée");
        verifierErreur(() -> g.ajouterArete(new Sommet(0), new Sommet(99)), "arête vers un sommet absent refusée");
        verifierErreur(() -> g.ajouterArete(new Sommet(4), new Sommet(4)), "boucle refusée");

        titre("Sommet et Arete");
        verifier(new Sommet(5).equals(new Sommet(5)), "deux sommets de même numéro sont égaux");
        Set<Sommet> ensemble = new HashSet<>();
        ensemble.add(new Sommet(5));
        ensemble.add(new Sommet(5));
        verifierEgal(1, ensemble.size(), "hashCode cohérent : un seul Sommet(5) dans un HashSet");
        Arete a = new Arete(new Sommet(1), new Sommet(2));
        Arete b = new Arete(new Sommet(2), new Sommet(1));
        verifier(a.equals(b) && a.hashCode() == b.hashCode(), "une arête n'a pas de sens (1-2 == 2-1)");
    }
}
