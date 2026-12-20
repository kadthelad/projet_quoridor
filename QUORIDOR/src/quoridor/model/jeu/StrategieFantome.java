package quoridor.model.jeu;

import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.List;
import java.util.Random;

/**
 * IA d'un fantôme (F3) : se rapproche de sa cible en suivant le plus court chemin du graphe.
 * - Blinky et Inky (id impair) chassent Pac-Man.
 * - Pinky et Clyde (id pair) vont garder la pac-gomme la plus proche de Pac-Man,
 *   sauf si Pac-Man est tout près d'eux : alors ils le chassent aussi.
 * En cas d'égalité entre deux cases, choix au hasard (pour que les fantômes ne fassent pas tous pareil).
 */
public class StrategieFantome implements StrategieOrdinateur {

    private static final int DISTANCE_CHASSE = 3;   // en dessous, tous les fantômes chassent Pac-Man

    private final Random m_hasard = new Random();

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (!(partie instanceof PartiePacman pacman)) return;

        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return;   // Partie.jouerTourOrdinateur fera passer le tour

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

    /** @return la case vers laquelle ce fantôme se dirige (Pac-Man, ou une pac-gomme à garder). */
    private Sommet choisirCible(PartiePacman partie, Joueur fantome, Graphe graphe) {
        Sommet positionPacman = partie.getPacman().getPosition();
        boolean gardien = (fantome.getId() % 2 == 0);
        if (!gardien) return positionPacman;

        List<Sommet> versPacman = graphe.plusCourtChemin(fantome.getPosition(), positionPacman);
        if (!versPacman.isEmpty() && versPacman.size() - 1 <= DISTANCE_CHASSE) return positionPacman;

        // La pac-gomme que Pac-Man atteindra le plus vite
        List<Sommet> versGomme = graphe.plusCourtCheminVersListe(positionPacman, partie.getPositionsPacGommes());
        if (versGomme.isEmpty()) return positionPacman;
        return versGomme.get(versGomme.size() - 1);
    }
}
