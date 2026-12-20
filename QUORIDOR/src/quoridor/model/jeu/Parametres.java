package quoridor.model.jeu;

/** Configuration choisie sur l'écran de paramètres, vérifiée à la construction. */
public class Parametres {

    public enum ModeDeJeu { CLASSIQUE, PAC_MAN }

    public enum NiveauOrdinateur { FACILE, MOYEN, IMITATION, DIFFICILE }

    private static final int[] TAILLES_VALIDES   = {9, 11};
    private static final int[] NB_JOUEURS_VALIDES = {2, 4};
    private static final int[] NB_MURS_VALIDES    = {8, 10, 12};
    private static final int NB_PAC_GOMMES_PAC_MAN = 4;

    private final ModeDeJeu modeDeJeu;
    private final int taillePlateau;
    private final int nbJoueurs;
    private final int nbMurs;
    private final int nbJoueursOrdinateur;
    private final NiveauOrdinateur niveauOrdinateur;
    private final boolean pacmanOrdinateur;
    private final boolean fantomesOrdinateur;

    public Parametres(ModeDeJeu modeDeJeu, int taillePlateau, int nbJoueurs, int nbMurs, int nbJoueursOrdinateur,
                      NiveauOrdinateur niveauOrdinateur, boolean pacmanOrdinateur, boolean fantomesOrdinateur) {
        if (modeDeJeu == null) throw new IllegalArgumentException("Le mode de jeu doit être choisi");
        if (niveauOrdinateur == null) throw new IllegalArgumentException("Le niveau de l'ordinateur doit être choisi");
        verifier(taillePlateau, TAILLES_VALIDES, "taille du plateau");
        verifier(nbJoueurs, NB_JOUEURS_VALIDES, "nombre de joueurs");
        verifier(nbMurs, NB_MURS_VALIDES, "nombre de murs");
        if (nbJoueursOrdinateur < 0 || nbJoueursOrdinateur > 1) {
            throw new IllegalArgumentException("Il peut y avoir 0 ou 1 ordinateur (reçu : " + nbJoueursOrdinateur + ")");
        }
        if (nbJoueursOrdinateur == 1 && (modeDeJeu != ModeDeJeu.CLASSIQUE || nbJoueurs != 2)) {
            throw new IllegalArgumentException("L'ordinateur n'est possible qu'en mode classique à 2 joueurs");
        }

        this.modeDeJeu = modeDeJeu;
        this.taillePlateau = taillePlateau;
        this.nbJoueurs = nbJoueurs;
        this.nbMurs = nbMurs;
        this.nbJoueursOrdinateur = nbJoueursOrdinateur;
        this.niveauOrdinateur = niveauOrdinateur;
        this.pacmanOrdinateur = pacmanOrdinateur;
        this.fantomesOrdinateur = fantomesOrdinateur;
    }

    /** Ordinateur difficile ; en Pac-Man, l'humain joue Pac-Man contre des fantômes ordinateur. */
    public Parametres(ModeDeJeu modeDeJeu, int taillePlateau, int nbJoueurs, int nbMurs, int nbJoueursOrdinateur) {
        this(modeDeJeu, taillePlateau, nbJoueurs, nbMurs, nbJoueursOrdinateur, NiveauOrdinateur.DIFFICILE, false, true);
    }

    /** Règles officielles : classique, 9x9, 2 joueurs, 10 murs. */
    public Parametres() {
        this(ModeDeJeu.CLASSIQUE, 9, 2, 10, 0);
    }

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

    public ModeDeJeu getModeDeJeu() { return modeDeJeu; }
    public int getTaillePlateau() { return taillePlateau; }
    public int getNbJoueurs() { return nbJoueurs; }
    public int getNbMurs() { return nbMurs; }
    public int getNbJoueursOrdinateur() { return nbJoueursOrdinateur; }
    public NiveauOrdinateur getNiveauOrdinateur() { return niveauOrdinateur; }
    public boolean isPacmanOrdinateur() { return pacmanOrdinateur; }
    public boolean isFantomesOrdinateur() { return fantomesOrdinateur; }

    private static void verifier(int valeur, int[] valides, String nom) {
        for (int v : valides) {
            if (v == valeur) return;
        }
        throw new IllegalArgumentException("Valeur invalide pour " + nom + " : " + valeur);
    }
}
