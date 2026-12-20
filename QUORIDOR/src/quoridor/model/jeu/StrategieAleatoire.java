package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.List;
import java.util.Random;

/**
 * Niveau "Facile" (E1, E2 et E3 niveau 1) : choix aléatoire entre déplacement et mur,
 * mur posé à un endroit tiré au sort (E2 niveau 2), déplacement aléatoire.
 * Contient aussi les petites méthodes utiles aux stratégies plus fortes, qui en héritent.
 */
public class StrategieAleatoire implements StrategieOrdinateur {

    protected final Random m_hasard = new Random();

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (joueur.peutPoserMur() && m_hasard.nextBoolean() && poserMurAleatoire(partie)) {
            return;
        }
        deplacerAleatoirement(partie, joueur);
    }

    /** @return true si un mur a pu être posé à un emplacement tiré au sort. */
    protected boolean poserMurAleatoire(Partie partie) {
        int taille = partie.getPlateau().getTaille();
        for (int essai = 0; essai < 30; essai++) {
            int ligne = m_hasard.nextInt(taille - 1);
            int colonne = m_hasard.nextInt(taille - 1);
            boolean horizontal = m_hasard.nextBoolean();
            if (partie.poserMur(ligne, colonne, horizontal)) return true;
        }
        return false;
    }

    /** @return true si le pion a été déplacé sur une case possible tirée au sort. */
    protected boolean deplacerAleatoirement(Partie partie, Joueur joueur) {
        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return false;
        Sommet choix = destinations.get(m_hasard.nextInt(destinations.size()));
        return partie.deplacerPion(choix.getId());
    }

    /**
     * @return le nombre de cases à parcourir (en contournant les murs) pour aller de depuis
     *         à la case de victoire la plus proche du joueur, ou Integer.MAX_VALUE si c'est impossible.
     */
    protected int distanceVersVictoire(Partie partie, Joueur joueur, Sommet depuis) {
        int distance = partie.getPlateau().getM_graphe().distanceVersListe(depuis, joueur.getSommetsVictoire());
        return distance < 0 ? Integer.MAX_VALUE : distance;
    }
}
