package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;

/**
 * Niveau "Moyen" (E3 niveau 2) : essaie d'abord d'aller vers l'avant, c'est-à-dire de se rapprocher
 * du bord d'arrivée "à vol d'oiseau" (sans réfléchir aux murs). Si aucune case ne le rapproche,
 * il se déplace au hasard. Murs : posés au hasard, une fois sur trois (hérité du niveau Facile).
 */
public class StrategieVersAvant extends StrategieAleatoire {

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (joueur.peutPoserMur() && m_hasard.nextInt(3) == 0 && poserMurAleatoire(partie)) {
            return;
        }
        deplacerVersAvant(partie, joueur);
    }

    /** Choisit au hasard parmi les cases qui rapprochent du bord d'arrivée ; sinon n'importe quelle case. */
    protected void deplacerVersAvant(Partie partie, Joueur joueur) {
        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return;

        int distanceActuelle = distanceAVolDOiseau(partie, joueur, joueur.getPosition());
        List<Sommet> versAvant = new ArrayList<>();
        for (Sommet destination : destinations) {
            if (distanceAVolDOiseau(partie, joueur, destination) < distanceActuelle) {
                versAvant.add(destination);
            }
        }

        if (versAvant.isEmpty()) {
            deplacerAleatoirement(partie, joueur);
        } else {
            Sommet choix = versAvant.get(m_hasard.nextInt(versAvant.size()));
            partie.deplacerPion(choix.getId());
        }
    }

    /** Nombre de lignes (ou de colonnes) qui séparent la case s du bord d'arrivée, sans tenir compte des murs. */
    protected int distanceAVolDOiseau(Partie partie, Joueur joueur, Sommet s) {
        Plateau plateau = partie.getPlateau();
        int min = Integer.MAX_VALUE;
        for (Sommet victoire : joueur.getSommetsVictoire()) {
            int d = Math.abs(plateau.ligne(s) - plateau.ligne(victoire))
                    + Math.abs(plateau.colonne(s) - plateau.colonne(victoire));
            min = Math.min(min, d);
        }
        return min;
    }
}
