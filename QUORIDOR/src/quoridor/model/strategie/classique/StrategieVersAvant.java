package quoridor.model.strategie.classique;

import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;
import quoridor.model.jeu.Plateau;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;

/** Niveau Moyen (E3 niveau 2) : essaie d'aller vers l'avant, sinon au hasard ; un mur au hasard 1 fois sur 3. */
public class StrategieVersAvant extends StrategieAleatoire {

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (joueur.peutPoserMur() && m_hasard.nextInt(3) == 0 && poserMurAleatoire(partie)) {
            return;
        }
        deplacerVersAvant(partie, joueur);
    }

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

    /** Lignes (ou colonnes) qui séparent s du bord d'arrivée, sans tenir compte des murs. */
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
