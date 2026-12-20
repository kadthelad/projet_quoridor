package quoridor.model.jeu;

public class Parametres {

    public enum ModeDeJeu { CLASSIQUE, PAC_MAN }

    private static final int[] TAILLES_VALIDES   = {9, 11};
    private static final int[] NB_JOUEURS_VALIDES = {2, 4};
    private static final int[] NB_MURS_VALIDES    = {8, 10, 12};
    private static final int NB_PAC_GOMMES_PAC_MAN = 4;

    private final ModeDeJeu modeDeJeu;
    private final int taillePlateau;   // 9 -> 9x9 (81 cases), 11 -> 11x11 (121 cases)
    private final int nbJoueurs;
    private final int nbMurs;
    private final int nbJoueursOrdinateur;

    public Parametres(ModeDeJeu modeDeJeu, int taillePlateau, int nbJoueurs, int nbMurs, int nbJoueursOrdinateur) {
        verifier(taillePlateau, TAILLES_VALIDES, "taille du plateau");
        verifier(nbJoueurs, NB_JOUEURS_VALIDES, "nombre de joueurs");
        verifier(nbMurs, NB_MURS_VALIDES, "nombre de murs");
        this.modeDeJeu = modeDeJeu;
        this.taillePlateau = taillePlateau;
        this.nbJoueurs = nbJoueurs;
        this.nbMurs = nbMurs;
        this.nbJoueursOrdinateur = nbJoueursOrdinateur;
    }

    /** Valeurs par défaut : classique, 9x9, 2 joueurs, 10 murs. */
    public Parametres() {
        this(ModeDeJeu.CLASSIQUE, 9, 2, 10, 0);
    }

    // --- Valeurs calculées (pas stockées, donc toujours cohérentes) ---

    public boolean estModePacMan() {
        return modeDeJeu == ModeDeJeu.PAC_MAN;
    }

    /** Un pion par joueur, plus Pac-Man en mode Pac-Man. */
    public int getNbPions() {
        return nbJoueurs + (estModePacMan() ? 1 : 0);
    }

    public int getNbPacGommes() {
        return estModePacMan() ? NB_PAC_GOMMES_PAC_MAN : 0;
    }

    public int getNbCases() {
        return taillePlateau * taillePlateau;
    }

    // --- Getters ---

    public ModeDeJeu getModeDeJeu() { return modeDeJeu; }
    public int getTaillePlateau() { return taillePlateau; }
    public int getNbJoueurs() { return nbJoueurs; }
    public int getNbMurs() { return nbMurs; }
    public int getNbJoueursOrdinateur() { return nbJoueursOrdinateur; }

    private static void verifier(int valeur, int[] valides, String nom) {
        for (int v : valides) {
            if (v == valeur) return;
        }
        throw new IllegalArgumentException("Valeur invalide pour " + nom + " : " + valeur);
    }
}