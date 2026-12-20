package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.List;

/** IA d'un fantôme (F3) : se rapproche de Pac-Man en empruntant le chemin le plus court possible. */
public class StrategieFantome implements StrategieOrdinateur {

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (!(partie instanceof PartiePacman pacman)) return;

        Sommet cible = pacman.getPacman().getPosition();
        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return;

        Sommet meilleure = destinations.get(0);
        int meilleureDistance = Integer.MAX_VALUE;
        for (Sommet destination : destinations) {
            List<Sommet> chemin = partie.getPlateau().getM_graphe().plusCourtChemin(destination, cible);
            int distance = chemin.isEmpty() ? Integer.MAX_VALUE : chemin.size();
            if (distance < meilleureDistance) {
                meilleureDistance = distance;
                meilleure = destination;
            }
        }
        partie.deplacerPion(meilleure.getId());
    }
}
