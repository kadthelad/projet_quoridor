package quoridor.model.strategie.pacman;

import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;
import quoridor.model.jeu.PartiePacman;
import quoridor.model.strategie.StrategieOrdinateur;
import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.List;
import java.util.Random;

/**
 * IA d'un fantôme : se rapproche de sa cible par le plus court chemin.
 * Blinky et Inky chassent Pac-Man ; Pinky et Clyde gardent la pac-gomme qu'il vise, sauf s'il est tout près.
 */
public class StrategieFantome implements StrategieOrdinateur {

    private static final int DISTANCE_CHASSE = 3;

    private final Random m_hasard = new Random();

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (!(partie instanceof PartiePacman pacman)) return;

        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return;

        Graphe graphe = partie.getPlateau().getM_graphe();
        Sommet cible = choisirCible(pacman, joueur, graphe);

        Sommet meilleure = null;
        int meilleureDistance = Integer.MAX_VALUE;
        for (Sommet destination : destinations) {
            List<Sommet> chemin = graphe.plusCourtChemin(destination, cible);
            int distance = chemin.isEmpty() ? Integer.MAX_VALUE : chemin.size() - 1;
            boolean egalite = (distance == meilleureDistance && m_hasard.nextBoolean());
            if (meilleure == null || distance < meilleureDistance || egalite) {
                meilleureDistance = distance;
                meilleure = destination;
            }
        }
        partie.deplacerPion(meilleure.getId());
    }

    private Sommet choisirCible(PartiePacman partie, Joueur fantome, Graphe graphe) {
        Sommet positionPacman = partie.getPacman().getPosition();
        boolean gardien = (fantome.getId() % 2 == 0);
        if (!gardien) return positionPacman;

        List<Sommet> versPacman = graphe.plusCourtChemin(fantome.getPosition(), positionPacman);
        if (!versPacman.isEmpty() && versPacman.size() - 1 <= DISTANCE_CHASSE) return positionPacman;

        List<Sommet> versGomme = graphe.plusCourtCheminVersListe(positionPacman, partie.getPositionsPacGommes());
        if (versGomme.isEmpty()) return positionPacman;
        return versGomme.get(versGomme.size() - 1);
    }
}
