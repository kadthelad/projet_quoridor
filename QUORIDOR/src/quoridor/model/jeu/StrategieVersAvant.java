package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.List;
import java.util.Random;

/**
 * Niveau 2 de E3 : essaie d'abord d'aller vers l'avant (se rapprocher de son objectif).
 * Hérite du placement de mur aléatoire de E2 niveau 2.
 */
public class StrategieVersAvant extends StrategieAleatoire {

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        Random rnd = new Random();
        if (joueur.peutPoserMur() && rnd.nextBoolean() && poserMurAleatoire(partie)) {
            return;
        }
        deplacerVersAvant(partie, joueur);
    }

    /** Parmi les coups possibles, choisit celui qui rapproche le plus d'une case de victoire. */
    protected void deplacerVersAvant(Partie partie, Joueur joueur) {
        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return;

        Sommet meilleure = destinations.get(0);
        int meilleureDistance = Integer.MAX_VALUE;
        for (Sommet destination : destinations) {
            int distance = distanceVersVictoire(partie, joueur, destination);
            if (distance < meilleureDistance) {
                meilleureDistance = distance;
                meilleure = destination;
            }
        }
        partie.deplacerPion(meilleure.getId());
    }
}
