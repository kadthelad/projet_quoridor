package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.List;

/**
 * Niveau 3 de E1, E2 et E3 : stratégie non aléatoire.
 * - Déplacement : suit le plus court chemin vers l'objectif (hérité de StrategieVersAvant,
 *   qui choisit déjà le coup le plus court puisque tous les coups possibles sont à une case
 *   ou un saut de distance).
 * - Mur : cible en priorité le chemin le plus court de l'adversaire le plus avancé, pour le ralentir.
 */
public class StrategiePlusCourtChemin extends StrategieVersAvant {

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (joueur.peutPoserMur() && poserMurBloquant(partie, joueur)) {
            return;
        }
        deplacerVersAvant(partie, joueur);
    }

    /** Essaie de poser un mur qui coupe le plus court chemin de l'adversaire le plus avancé. */
    private boolean poserMurBloquant(Partie partie, Joueur moi) {
        Joueur adversaire = adversaireLePlusAvance(partie, moi);
        if (adversaire == null) return false;

        List<Sommet> chemin = plusCourtCheminJoueur(partie, adversaire);
        for (Sommet etape : chemin) {
            int l = partie.getPlateau().ligne(etape);
            int c = partie.getPlateau().colonne(etape);
            // Les 4 murs qui pourraient toucher cette case, dans les deux orientations
            int[][] ancrages = { {l - 1, c - 1}, {l - 1, c}, {l, c - 1}, {l, c} };
            for (int[] ancrage : ancrages) {
                if (partie.poserMur(ancrage[0], ancrage[1], true)) return true;
                if (partie.poserMur(ancrage[0], ancrage[1], false)) return true;
            }
        }
        return false;
    }

    private Joueur adversaireLePlusAvance(Partie partie, Joueur moi) {
        Joueur meilleur = null;
        int meilleureDistance = Integer.MAX_VALUE;
        for (Joueur j : partie.getJoueurs()) {
            if (j == moi) continue;
            int distance = distanceVersVictoire(partie, j, j.getPosition());
            if (distance < meilleureDistance) {
                meilleureDistance = distance;
                meilleur = j;
            }
        }
        return meilleur;
    }

    private List<Sommet> plusCourtCheminJoueur(Partie partie, Joueur joueur) {
        List<Sommet> meilleur = List.of();
        for (Sommet victoire : joueur.getSommetsVictoire()) {
            List<Sommet> chemin = partie.getPlateau().getM_graphe().plusCourtChemin(joueur.getPosition(), victoire);
            if (!chemin.isEmpty() && (meilleur.isEmpty() || chemin.size() < meilleur.size())) {
                meilleur = chemin;
            }
        }
        return meilleur;
    }
}
