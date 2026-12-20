package quoridor.controller;

import quoridor.model.jeu.Parametres;
import quoridor.model.jeu.Partie;
import quoridor.model.jeu.PartiePacman;
import quoridor.model.jeu.PartieQuoridor;
import quoridor.model.observer.QuoridorObserver;
import quoridor.view.Ecran.*;

import javax.swing.*;
import java.util.List;

/**
 * Contrôleur (MVC) : traduit les actions de la vue en actions sur le modèle, choisit l'écran affiché,
 * et, en observant le modèle, fait jouer l'ordinateur après un court délai.
 */
public class QuoridorController implements QuoridorObserver {

    /** Laisse le temps au joueur humain de voir le coup de l'ordinateur (G3). */
    public static final int DELAI_ORDINATEUR_MS = 600;
    /** Laisse voir le dernier coup avant l'écran de fin. */
    public static final int DELAI_FIN_DE_PARTIE_MS = 1500;

    private Partie m_partie;
    private PartiePacman m_apercu_pacman;        // partie Pac-Man en préparation sur l'écran de placement
    private EcranMainMenu m_fenetre;
    private EcranDeJeu m_ecran_jeu;
    private Parametres m_derniers_parametres;
    private List<int[]> m_derniers_murs_pacman;  // pour rejouer avec les mêmes murs

    public QuoridorController() {
    }

    public void setFenetre(EcranMainMenu fenetre) {
        m_fenetre = fenetre;
    }

    public Partie getPartie() { return m_partie; }

    public Parametres getDerniersParametres() { return m_derniers_parametres; }

    // ===== Navigation =====

    public void afficherParametres() {
        arreterPartie();
        m_fenetre.changeEcran(new EcranSettings(this, m_derniers_parametres));
    }

    public void retourMenu() {
        arreterPartie();
        m_fenetre.afficherAccueil();
    }

    /** Mode classique : la partie démarre ; mode Pac-Man : on passe d'abord par le placement des murs. */
    public void lancerPartie(Parametres parametres) {
        if (parametres == null) throw new IllegalArgumentException("Paramètres manquants");
        m_derniers_parametres = parametres;
        if (parametres.estModePacMan()) {
            m_apercu_pacman = new PartiePacman(parametres);
            m_fenetre.changeEcran(new EcranPlacementMurs(this, m_apercu_pacman));
        } else {
            demarrerPartie(new PartieQuoridor(parametres));
        }
    }

    // ===== Placement des murs (mode Pac-Man) =====

    public void placementFixe() {
        if (m_apercu_pacman != null) m_apercu_pacman.placerMursFixes();
    }

    public void placementAleatoire() {
        if (m_apercu_pacman != null) m_apercu_pacman.placerMursAleatoires();
    }

    public void viderMursPlacement() {
        if (m_apercu_pacman != null) m_apercu_pacman.viderMurs();
    }

    /** Enlève le mur s'il existe, l'ajoute sinon. @return null si c'est fait, sinon le message d'erreur */
    public String clicMurPlacement(int ligne, int colonne, boolean horizontal) {
        if (m_apercu_pacman == null) return "Aucune partie en préparation.";
        if (m_apercu_pacman.getPlateau().murPresent(ligne, colonne, horizontal)) {
            m_apercu_pacman.retirerMurInitial(ligne, colonne, horizontal);
            return null;
        }
        String raison = m_apercu_pacman.raisonMurInitialImpossible(ligne, colonne, horizontal);
        if (raison != null) return raison;
        m_apercu_pacman.poserMurInitial(ligne, colonne, horizontal);
        return null;
    }

    /** @return null si la partie démarre, sinon le message d'erreur */
    public String demarrerPartiePacman() {
        if (m_apercu_pacman == null) return "Aucune partie en préparation.";
        int manquants = PartiePacman.NB_MURS_PACMAN - m_apercu_pacman.getNbMursPlaces();
        if (manquants > 0) return "Il manque encore " + manquants + " mur(s).";

        m_derniers_murs_pacman = m_apercu_pacman.getPlateau().getMurs();
        PartiePacman partie = m_apercu_pacman;
        m_apercu_pacman = null;
        demarrerPartie(partie);
        return null;
    }

    /** Même type de partie, mêmes paramètres, et mêmes murs en Pac-Man (C6). */
    public void recommencer() {
        if (m_derniers_parametres == null) {
            retourMenu();
            return;
        }
        if (m_derniers_parametres.estModePacMan()) {
            PartiePacman partie = new PartiePacman(m_derniers_parametres);
            if (m_derniers_murs_pacman != null) partie.placerMurs(m_derniers_murs_pacman);
            demarrerPartie(partie);
        } else {
            demarrerPartie(new PartieQuoridor(m_derniers_parametres));
        }
    }

    /** MVC : la vue et le contrôleur s'abonnent au modèle avant le début de la partie. */
    private void demarrerPartie(Partie partie) {
        arreterPartie();
        m_partie = partie;
        m_ecran_jeu = (partie instanceof PartiePacman) ? new EcranPacman(this) : new EcranQuoridor(this);
        m_partie.addObserver(this);
        m_partie.addObserver(m_ecran_jeu);
        m_fenetre.changeEcran(m_ecran_jeu);
        m_partie.commencerPartie();
    }

    private void arreterPartie() {
        if (m_partie != null) {
            m_partie.removeObserver(this);
            if (m_ecran_jeu != null) m_partie.removeObserver(m_ecran_jeu);
        }
        m_partie = null;
        m_ecran_jeu = null;
    }

    // ===== Clics pendant la partie (un coup refusé par le modèle ne fait simplement rien) =====

    public void clicCase(int ligne, int colonne) {
        if (!humainPeutJouer() || !m_partie.getPlateau().caseValide(ligne, colonne)) return;
        m_partie.deplacerPion(m_partie.getPlateau().sommet(ligne, colonne).getId());
    }

    public void clicMur(int ligne, int colonne, boolean horizontal) {
        if (!humainPeutJouer()) return;
        m_partie.poserMur(ligne, colonne, horizontal);
    }

    /** Pendant le tour de l'ordinateur, les clics sont ignorés. */
    private boolean humainPeutJouer() {
        return m_partie != null && !m_partie.estTerminee() && !m_partie.getJoueurCourant().estOrdinateur();
    }

    // ===== Observateur : enchaîne les tours et la fin de partie =====

    @Override
    public void partieCommencee(int taille, int nbJoueurs) { }

    @Override
    public void pionDeplace(int idJoueur, int depart, int destination) { }

    @Override
    public void murPose(int ligne, int colonne, boolean horizontal) { }

    @Override
    public void joueurActifChange(int idJoueur) {
        if (m_partie == null || m_partie.estTerminee()) return;

        if (m_partie.getJoueurCourant().estOrdinateur()) {
            plusTard(DELAI_ORDINATEUR_MS, m_partie, () -> m_partie.jouerTourOrdinateur());
        } else if (!m_partie.peutAgir(m_partie.getJoueurCourant())) {
            plusTard(DELAI_ORDINATEUR_MS, m_partie, () -> m_partie.passerTour());
        }
    }

    @Override
    public void partieTerminee(String vainqueur) {
        Partie partieFinie = m_partie;
        plusTard(DELAI_FIN_DE_PARTIE_MS, partieFinie,
                () -> m_fenetre.changeEcran(new EcranFinDePartie(this, vainqueur, partieFinie)));
    }

    /**
     * Lance action après un délai, dans le thread de Swing (javax.swing.Timer), seulement si la partie
     * est toujours celle en cours : le joueur a pu revenir au menu ou relancer une partie entre-temps.
     */
    private void plusTard(int delaiMs, Partie partieConcernee, Runnable action) {
        Timer minuteur = new Timer(delaiMs, e -> {
            if (partieConcernee != null && partieConcernee == m_partie) {
                action.run();
            }
        });
        minuteur.setRepeats(false);
        minuteur.start();
    }
}
