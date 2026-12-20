package quoridor.model.strategie.pacman;

import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;
import quoridor.model.jeu.PartiePacman;
import quoridor.model.strategie.StrategieOrdinateur;
import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * IA de Pac-Man : chaque case possible reçoit une note, la plus petite gagne.
 * Manger un fantôme pendant le bonus > se rapprocher d'une pac-gomme > éviter une case voisine d'un fantôme.
 */
public class StrategiePacman implements StrategieOrdinateur {

    private static final int NOTE_MANGER_FANTOME = -100;
    private static final int PENALITE_DANGER = 1000;

    private final Random m_hasard = new Random();

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (!(partie instanceof PartiePacman pacman)) return;

        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return;

        Sommet meilleure = null;
        int meilleureNote = Integer.MAX_VALUE;
        for (Sommet destination : destinations) {
            int note = noter(pacman, destination);
            boolean egalite = (note == meilleureNote && m_hasard.nextBoolean());
            if (meilleure == null || note < meilleureNote || egalite) {
                meilleureNote = note;
                meilleure = destination;
            }
        }
        partie.deplacerPion(meilleure.getId());
    }

    private int noter(PartiePacman partie, Sommet destination) {
        Graphe graphe = partie.getPlateau().getM_graphe();

        if (partie.estEnBonus() && partie.fantomeSur(destination) != null) {
            return NOTE_MANGER_FANTOME;
        }

        int distanceGomme = graphe.distanceVersListe(destination, partie.getPositionsPacGommes());
        if (distanceGomme < 0) distanceGomme = 50;
        int note = distanceGomme * 10;

        // Sur une pac-gomme il rejoue tout de suite : pas de danger à cet endroit
        if (!partie.estPacGomme(destination)) {
            List<Sommet> cible = new ArrayList<>();
            cible.add(destination);
            for (Joueur fantome : partie.getFantomes()) {
                if (partie.estMange(fantome)) continue;
                int d = graphe.distanceVersListe(fantome.getPosition(), cible);
                if (d >= 0 && d <= 1) note += PENALITE_DANGER;
            }
        }
        return note;
    }
}
