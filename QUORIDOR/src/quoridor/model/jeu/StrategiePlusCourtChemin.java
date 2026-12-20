package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.List;

/**
 * Niveau "Difficile" (E1, E2 et E3 niveau 3) : aucune décision au hasard.
 * - E1 : il pose un mur seulement si l'adversaire est plus près du but que lui
 *   et qu'un mur le ralentit vraiment ; sinon il avance.
 * - E2 : le mur choisi est celui qui rallonge le plus le chemin de l'adversaire
 *   (moins ce qu'il rallonge le sien). On essaie chaque emplacement sur le vrai plateau, puis on l'enlève.
 * - E3 : déplacement sur le plus court chemin (calculé dans le graphe, donc en contournant les murs).
 */
public class StrategiePlusCourtChemin extends StrategieVersAvant {

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        Joueur adversaire = adversaireLePlusAvance(partie, joueur);
        if (adversaire != null && joueur.peutPoserMur()) {
            int maDistance = distanceVersVictoire(partie, joueur, joueur.getPosition());
            int saDistance = distanceVersVictoire(partie, adversaire, adversaire.getPosition());
            if (saDistance < maDistance) {
                // Un mur coûte cher : loin du but, il doit faire perdre au moins 2 coups à l'adversaire
                int gainMinimum = (saDistance <= 3) ? 1 : 2;
                if (poserMeilleurMur(partie, joueur, adversaire, gainMinimum)) return;
            }
        }
        deplacerPlusCourtChemin(partie, joueur);
    }

    /** Va sur la case possible qui est la plus proche (en contournant les murs) d'une case de victoire. */
    protected void deplacerPlusCourtChemin(Partie partie, Joueur joueur) {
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

    /** @return true si un mur faisant perdre au moins gainMinimum coups à l'adversaire a été posé. */
    protected boolean poserMeilleurMur(Partie partie, Joueur moi, Joueur adversaire, int gainMinimum) {
        int[] mur = chercherMeilleurMur(partie, moi, adversaire);
        if (mur == null || mur[3] < gainMinimum) return false;
        return partie.poserMur(mur[0], mur[1], mur[2] == 1);
    }

    /**
     * Essaie tous les emplacements de mur et garde le meilleur.
     * @return {ligne, colonne, 1 si horizontal / 0 si vertical, gain} ou null si aucun mur n'est utile
     */
    protected int[] chercherMeilleurMur(Partie partie, Joueur moi, Joueur adversaire) {
        Plateau plateau = partie.getPlateau();
        int taille = plateau.getTaille();
        int saDistanceAvant = distanceVersVictoire(partie, adversaire, adversaire.getPosition());
        int maDistanceAvant = distanceVersVictoire(partie, moi, moi.getPosition());

        int[] meilleur = null;
        int meilleurGain = 0;
        boolean[] orientations = {true, false};

        for (int l = 0; l < taille - 1; l++) {
            for (int c = 0; c < taille - 1; c++) {
                for (boolean horizontal : orientations) {
                    // Essai : on pose le mur (seulement s'il respecte les règles)...
                    if (!plateau.poserMur(l, c, horizontal, partie::tousOntUnChemin)) continue;
                    int saDistance = distanceVersVictoire(partie, adversaire, adversaire.getPosition());
                    int maDistance = distanceVersVictoire(partie, moi, moi.getPosition());
                    // ...puis on l'enlève tout de suite
                    plateau.retirerMur(l, c, horizontal);

                    int gain = (saDistance - saDistanceAvant) - (maDistance - maDistanceAvant);
                    if (gain > meilleurGain) {
                        meilleurGain = gain;
                        meilleur = new int[]{l, c, horizontal ? 1 : 0, gain};
                    }
                }
            }
        }
        return meilleur;
    }

    /** @return l'adversaire le plus proche de sa ligne d'arrivée (celui qu'il faut ralentir). */
    protected Joueur adversaireLePlusAvance(Partie partie, Joueur moi) {
        Joueur meilleur = null;
        int meilleureDistance = Integer.MAX_VALUE;
        for (Joueur j : partie.getJoueurs()) {
            if (j == moi) continue;
            int distance = distanceVersVictoire(partie, j, j.getPosition());
            if (meilleur == null || distance < meilleureDistance) {
                meilleureDistance = distance;
                meilleur = j;
            }
        }
        return meilleur;
    }
}
