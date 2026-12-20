package quoridor.tests;

import quoridor.model.jeu.Parametres;
import quoridor.model.jeu.Plateau;
import quoridor.utils.Math.Graphe;

import static quoridor.tests.Verif.*;

/** Petits tests de la pose et du retrait des murs sur le Plateau (C3 niveau 2). */
public class TestPlateau {

    public static void lancer() {
        titre("Plateau");
        Plateau p = new Plateau(new Parametres());
        Graphe g = p.getM_graphe();

        verifier(p.poserMur(0, 0, true, null), "mur horizontal en (0,0) posé");
        verifier(p.murHorizontalPresent(0, 0), "le mur est bien enregistré");
        verifier(!g.existeArete(p.sommet(0, 0), p.sommet(1, 0)), "il coupe le passage (0,0)-(1,0)");
        verifier(!g.existeArete(p.sommet(0, 1), p.sommet(1, 1)), "il coupe le passage (0,1)-(1,1)");
        verifier(g.existeArete(p.sommet(0, 0), p.sommet(0, 1)), "il ne coupe pas le passage (0,0)-(0,1)");

        verifier(!p.poserMur(0, 0, true, null), "même mur refusé");
        verifier(!p.poserMur(0, 0, false, null), "mur qui le croise en son milieu refusé");
        verifier(!p.poserMur(0, 1, true, null), "mur qui le chevauche refusé");
        verifier(p.poserMur(0, 2, true, null), "mur juste à côté accepté");
        verifier(!p.poserMur(8, 0, true, null), "mur hors du plateau refusé (dernière ligne)");
        verifier(!p.poserMur(-1, 0, true, null), "mur hors du plateau refusé (négatif)");
        verifierEgal(2, p.getMurs().size(), "2 murs sur le plateau");

        verifier(!p.poserMur(4, 4, false, graphe -> false), "mur refusé par la règle passée en paramètre");
        verifier(g.existeArete(p.sommet(4, 4), p.sommet(4, 5)), "après un refus, le graphe est remis comme avant");

        verifier(p.retirerMur(0, 0, true), "on peut retirer un mur");
        verifier(g.existeArete(p.sommet(0, 0), p.sommet(1, 0)), "le passage est rendu");
        verifier(!p.retirerMur(0, 0, true), "on ne retire pas un mur absent");
        p.retirerTousLesMurs();
        verifierEgal(0, p.getMurs().size(), "plus aucun mur après retirerTousLesMurs");
        verifier(g.estConnexe(), "plateau vide connexe");
    }
}
