package quoridor.model.strategie.classique;

import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;
import quoridor.model.strategie.StrategieOrdinateur;
import quoridor.utils.Math.Sommet;

import java.util.List;
import java.util.Random;

/** Niveau Facile (E1, E2, E3 niveau 1) : mur ou déplacement au hasard. Base des autres niveaux. */
public class StrategieAleatoire implements StrategieOrdinateur {

    protected final Random m_hasard = new Random();

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (joueur.peutPoserMur() && m_hasard.nextBoolean() && poserMurAleatoire(partie)) {
            return;
        }
        deplacerAleatoirement(partie, joueur);
    }

    protected boolean poserMurAleatoire(Partie partie) {
        int taille = partie.getPlateau().getTaille();
        for (int essai = 0; essai < 30; essai++) {
            int ligne = m_hasard.nextInt(taille - 1);
            int colonne = m_hasard.nextInt(taille - 1);
            if (partie.poserMur(ligne, colonne, m_hasard.nextBoolean())) return true;
        }
        return false;
    }

    protected boolean deplacerAleatoirement(Partie partie, Joueur joueur) {
        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return false;
        Sommet choix = destinations.get(m_hasard.nextInt(destinations.size()));
        return partie.deplacerPion(choix.getId());
    }

    /** Longueur du plus court chemin (murs contournés) vers une case de victoire, MAX_VALUE si aucun. */
    protected int distanceVersVictoire(Partie partie, Joueur joueur, Sommet depuis) {
        int distance = partie.getPlateau().getM_graphe().distanceVersListe(depuis, joueur.getSommetsVictoire());
        return distance < 0 ? Integer.MAX_VALUE : distance;
    }
}
