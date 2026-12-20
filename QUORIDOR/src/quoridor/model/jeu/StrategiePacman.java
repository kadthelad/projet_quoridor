package quoridor.model.jeu;

import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * IA de Pac-Man (quand c'est l'ordinateur qui joue Pac-Man).
 * Chaque case possible reçoit une note, la plus petite gagne :
 * - pendant son bonus, manger un fantôme est le meilleur coup ;
 * - sinon on se rapproche de la pac-gomme la plus proche ;
 * - grosse pénalité si un fantôme est juste à côté de la case (il pourrait l'attraper au tour suivant).
 * Il ne se méfie pas des fantômes plus éloignés : c'est voulu, pour qu'on puisse le battre
 * quand on joue les fantômes (sur 200 parties ordinateur contre ordinateur, Pac-Man en gagne environ 1/3).
 */
public class StrategiePacman implements StrategieOrdinateur {

    private static final int NOTE_MANGER_FANTOME = -100;
    private static final int PENALITE_DANGER = 1000;   // un fantôme à 1 case de la destination

    private final Random m_hasard = new Random();

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (!(partie instanceof PartiePacman pacman)) return;

        List<Sommet> destinations = partie.destinationsPossibles(joueur);
        if (destinations.isEmpty()) return;   // Partie.jouerTourOrdinateur fera passer le tour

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

    /** Plus la note est petite, meilleure est la case. */
    private int noter(PartiePacman partie, Sommet destination) {
        Graphe graphe = partie.getPlateau().getM_graphe();

        if (partie.estEnBonus() && partie.fantomeSur(destination) != null) {
            return NOTE_MANGER_FANTOME;
        }

        int distanceGomme = graphe.distanceVersListe(destination, partie.getPositionsPacGommes());
        if (distanceGomme < 0) distanceGomme = 50;   // aucune gomme atteignable depuis cette case
        int note = distanceGomme * 10;

        // Sur une pac-gomme, Pac-Man rejoue tout de suite : pas de danger à cet endroit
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
