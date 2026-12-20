package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.ArrayList;

/** Partie classique : un joueur gagne quand il atteint le bord opposé à son départ. */
public class PartieQuoridor extends Partie {

    // Côté de départ de chaque joueur, par indice : 0 = haut, 1 = bas, 2 = gauche, 3 = droite
    private static final int HAUT = 0, BAS = 1, GAUCHE = 2, DROITE = 3;

    public PartieQuoridor(Parametres parametres) {
        super(parametres);
        m_joueurs = creerJoueurs(parametres);
    }

    private ArrayList<Joueur> creerJoueurs(Parametres parametres) {
        int taille = parametres.getTaillePlateau();
        int milieu = taille / 2;
        int nbJoueurs = parametres.getNbJoueurs();
        int nbOrdinateurs = parametres.getNbJoueursOrdinateur();

        // Positions de départ (ligne, colonne) pour chaque côté
        int[][] depart = {
                {0, milieu},          // HAUT
                {taille - 1, milieu}, // BAS
                {milieu, 0},          // GAUCHE
                {milieu, taille - 1}, // DROITE
        };

        ArrayList<Joueur> joueurs = new ArrayList<>();
        for (int i = 0; i < nbJoueurs; i++) {
            Sommet position = m_plateau.sommet(depart[i][0], depart[i][1]);
            ArrayList<Sommet> victoire = casesDuBordOppose(taille, i);

            boolean estOrdinateur = i >= (nbJoueurs - nbOrdinateurs);
            if (estOrdinateur) {
                joueurs.add(new JoueurOrdinateur(i, "Ordinateur", position, victoire,
                        parametres.getNbMurs(), creerStrategie(parametres.getNiveauOrdinateur())));
            } else {
                joueurs.add(new JoueurHumain(i, "Joueur " + (i + 1), position, victoire, parametres.getNbMurs()));
            }
        }
        return joueurs;
    }

    /** Une stratégie par niveau d'ordinateur (patron Stratégie). */
    private StrategieOrdinateur creerStrategie(Parametres.NiveauOrdinateur niveau) {
        switch (niveau) {
            case FACILE:    return new StrategieAleatoire();        // E1, E2, E3 niveau 1 (et E2 niveau 2)
            case MOYEN:     return new StrategieVersAvant();        // E3 niveau 2
            case IMITATION: return new StrategieImitation();        // E1 niveau 2
            default:        return new StrategiePlusCourtChemin();  // E1, E2, E3 niveau 3
        }
    }

    /** @return toutes les cases du bord opposé au côté de départ du joueur i (0=haut,1=bas,2=gauche,3=droite). */
    private ArrayList<Sommet> casesDuBordOppose(int taille, int indiceJoueur) {
        int cote = indiceJoueur;
        int coteOppose = (cote % 2 == 0) ? cote + 1 : cote - 1; // haut<->bas, gauche<->droite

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

    /** Rien de spécial à faire en mode classique. */
    @Override
    protected void actionsFinDeTour() {
        // aucune action supplémentaire : le mode classique n'a que déplacement/mur
    }

    /** @return true si un joueur a atteint une de ses cases de victoire */
    @Override
    protected boolean verifierFinDePartie() {
        for (Joueur j : m_joueurs) {
            if (j.aGagne()) return true;
        }
        return false;
    }
}
