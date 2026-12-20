package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.List;
import java.util.Random;

/** Niveau 1 de E1, E2 et E3 : choix aléatoire entre déplacement et mur, et coup aléatoire. */
public class StrategieAleatoire implements StrategieOrdinateur {

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        Random rnd = new Random();
        if (joueur.peutPoserMur() && rnd.nextBoolean() && poserMurAleatoire(partie)) {
            return;
        }
        deplacerAleatoirement(partie, joueur);
    }

    /** @return true si un mur a pu être posé à un emplacement tiré au sort. */
    protected boolean poserMurAleatoire(Partie partie) {
        Random rnd = new Random();
        int taille = partie.getPlateau().getTaille();
        for (int essai = 0; essai < 20; essai++) {
            int ligne = rnd.nextInt(taille - 1);
            int colonne = rnd.nextInt(taille - 1);
            boolean horizontal = rnd.nextBoolean();
            if (partie.poserMur(ligne, colonne, horizontal)) return true;
        }
        return false;
    }

    protected void deplacerAleatoirement(Partie partie, Joueur joueur) {
        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return;
        Sommet choix = destinations.get(new Random().nextInt(destinations.size()));
        partie.deplacerPion(choix.getId());
    }

    /** @return la plus courte distance (en cases) entre depuis et une case de victoire de joueur. */
    protected int distanceVersVictoire(Partie partie, Joueur joueur, Sommet depuis) {
        int min = Integer.MAX_VALUE;
        for (Sommet victoire : joueur.getSommetsVictoire()) {
            List<Sommet> chemin = partie.getPlateau().getM_graphe().plusCourtChemin(depuis, victoire);
            if (!chemin.isEmpty()) min = Math.min(min, chemin.size());
        }
        return min;
    }
}
