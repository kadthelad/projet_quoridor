package quoridor.model.jeu;

import quoridor.model.strategie.StrategieOrdinateur;
import quoridor.model.strategie.classique.StrategieAleatoire;
import quoridor.model.strategie.classique.StrategieImitation;
import quoridor.model.strategie.classique.StrategiePlusCourtChemin;
import quoridor.model.strategie.classique.StrategieVersAvant;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;

/** Partie classique à 2 ou 4 joueurs : on gagne en atteignant le bord opposé à son départ. */
public class PartieQuoridor extends Partie {

    private static final int HAUT = 0, BAS = 1, GAUCHE = 2, DROITE = 3;

    public PartieQuoridor(Parametres parametres) {
        super(parametres);
        m_joueurs = creerJoueurs(parametres);
    }

    /** Le joueur i part du côté i (haut, bas, gauche, droite) ; l'ordinateur est le dernier joueur. */
    private ArrayList<Joueur> creerJoueurs(Parametres parametres) {
        int taille = parametres.getTaillePlateau();
        int milieu = taille / 2;
        int nbJoueurs = parametres.getNbJoueurs();
        int nbOrdinateurs = parametres.getNbJoueursOrdinateur();
        int[][] depart = { {0, milieu}, {taille - 1, milieu}, {milieu, 0}, {milieu, taille - 1} };

        ArrayList<Joueur> joueurs = new ArrayList<>();
        for (int i = 0; i < nbJoueurs; i++) {
            Sommet position = m_plateau.sommet(depart[i][0], depart[i][1]);
            ArrayList<Sommet> victoire = casesDuBordOppose(taille, i);

            if (i >= nbJoueurs - nbOrdinateurs) {
                joueurs.add(new JoueurOrdinateur(i, "Ordinateur", position, victoire,
                        parametres.getNbMurs(), creerStrategie(parametres.getNiveauOrdinateur())));
            } else {
                joueurs.add(new JoueurHumain(i, "Joueur " + (i + 1), position, victoire, parametres.getNbMurs()));
            }
        }
        return joueurs;
    }

    private StrategieOrdinateur creerStrategie(Parametres.NiveauOrdinateur niveau) {
        switch (niveau) {
            case FACILE:    return new StrategieAleatoire();
            case MOYEN:     return new StrategieVersAvant();
            case IMITATION: return new StrategieImitation();
            default:        return new StrategiePlusCourtChemin();
        }
    }

    private ArrayList<Sommet> casesDuBordOppose(int taille, int cote) {
        int coteOppose = (cote % 2 == 0) ? cote + 1 : cote - 1;   // haut <-> bas, gauche <-> droite

        ArrayList<Sommet> cases = new ArrayList<>();
        for (int k = 0; k < taille; k++) {
            switch (coteOppose) {
                case HAUT   -> cases.add(m_plateau.sommet(0, k));
                case BAS    -> cases.add(m_plateau.sommet(taille - 1, k));
                case GAUCHE -> cases.add(m_plateau.sommet(k, 0));
                case DROITE -> cases.add(m_plateau.sommet(k, taille - 1));
                default -> throw new IllegalStateException();
            }
        }
        return cases;
    }

    @Override
    protected void actionsFinDeTour() {
    }

    @Override
    protected boolean verifierFinDePartie() {
        for (Joueur j : m_joueurs) {
            if (j.aGagne()) return true;
        }
        return false;
    }
}
