package quoridor.model.strategie.classique;

import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;
import quoridor.model.jeu.Plateau;
import quoridor.utils.Math.Sommet;

import java.util.List;

/**
 * Niveau Difficile (E1, E2, E3 niveau 3) : avance sur le plus court chemin, et pose un mur seulement
 * si l'adversaire est en avance, en choisissant celui qui le ralentit le plus.
 */
public class StrategiePlusCourtChemin extends StrategieVersAvant {

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        Joueur adversaire = adversaireLePlusAvance(partie, joueur);
        if (adversaire != null && joueur.peutPoserMur()) {
            int maDistance = distanceVersVictoire(partie, joueur, joueur.getPosition());
            int saDistance = distanceVersVictoire(partie, adversaire, adversaire.getPosition());
            if (saDistance < maDistance) {
                // Loin du but, un mur doit lui faire perdre au moins 2 coups pour valoir le coup
                int gainMinimum = (saDistance <= 3) ? 1 : 2;
                if (poserMeilleurMur(partie, joueur, adversaire, gainMinimum)) return;
            }
        }
        deplacerPlusCourtChemin(partie, joueur);
    }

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

    protected boolean poserMeilleurMur(Partie partie, Joueur moi, Joueur adversaire, int gainMinimum) {
        int[] mur = chercherMeilleurMur(partie, moi, adversaire);
        if (mur == null || mur[3] < gainMinimum) return false;
        return partie.poserMur(mur[0], mur[1], mur[2] == 1);
    }

    /**
     * Essaie chaque emplacement sur le vrai plateau puis enlève le mur aussitôt.
     * Gain = cases ajoutées au chemin de l'adversaire - cases ajoutées au mien.
     * @return {ligne, colonne, 1/0 pour horizontal, gain}, ou null si aucun mur n'est utile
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
                    if (!plateau.poserMur(l, c, horizontal, partie::tousOntUnChemin)) continue;
                    int saDistance = distanceVersVictoire(partie, adversaire, adversaire.getPosition());
                    int maDistance = distanceVersVictoire(partie, moi, moi.getPosition());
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

    /** L'adversaire le plus proche de son arrivée : celui qu'il faut ralentir. */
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
