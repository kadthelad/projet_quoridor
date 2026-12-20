package quoridor.controller;

import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Parametres;
import quoridor.model.jeu.Partie;
import quoridor.model.jeu.PartiePacman;
import quoridor.model.jeu.PartieQuoridor;
import quoridor.model.observer.QuoridorObserver;
import quoridor.view.Ecran.*;

import javax.swing.*;
import java.util.List;

/**
 * Reçoit les actions de la vue et les traduit en actions sur le modèle.
 * Crée la bonne sous-classe de Partie (PartieQuoridor ou PartiePacman) selon les paramètres,
 * choisit l'écran affiché, et déclenche le tour de l'ordinateur après un court délai.
 */
public class QuoridorController implements QuoridorObserver {

    /** Délai avant le coup de l'ordinateur : le joueur humain a le temps de voir ce qui se passe (G3). */
    public static final int DELAI_ORDINATEUR_MS = 600;
    /** Délai avant l'écran de fin : on voit le dernier coup sur le plateau. */
    public static final int DELAI_FIN_DE_PARTIE_MS = 1500;

    private Partie m_partie;                     // null tant qu'aucune partie n'est lancée
    private PartiePacman m_apercu_pacman;        // partie Pac-Man en préparation (écran de placement)
    private EcranMainMenu m_fenetre;
    private EcranDeJeu m_ecran_jeu;
    private Parametres m_derniers_parametres;
    private List<int[]> m_derniers_murs_pacman;  // pour "Rejouer" avec les mêmes murs

    public QuoridorController() {
    }

    /** Relie le contrôleur à la fenêtre principale (appelé depuis Main). */
    public void setFenetre(EcranMainMenu fenetre) {
        m_fenetre = fenetre;
    }

    public Partie getPartie() { return m_partie; }

    public Parametres getDerniersParametres() { return m_derniers_parametres; }

    // =====================================================================
    // Navigation entre les écrans
    // =====================================================================

    public void afficherParametres() {
        arreterPartie();
        m_fenetre.changeEcran(new EcranSettings(this, m_derniers_parametres));
    }

    /** Retour à l'écran d'accueil. */
    public void retourMenu() {
        arreterPartie();
        m_fenetre.afficherAccueil();
    }

    // =====================================================================
    // Lancement d'une partie
    // =====================================================================

    /**
     * Mode classique : crée directement la PartieQuoridor et démarre.
     * Mode Pac-Man : passe d'abord par l'écran de placement des murs (G2).
     */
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

    // --- Écran de placement des murs (mode Pac-Man, F1) ---

    public void placementFixe() {
        if (m_apercu_pacman != null) m_apercu_pacman.placerMursFixes();
    }

    public void placementAleatoire() {
        if (m_apercu_pacman != null) m_apercu_pacman.placerMursAleatoires();
    }

    public void viderMursPlacement() {
        if (m_apercu_pacman != null) m_apercu_pacman.viderMurs();
    }

    /**
     * Clic sur un emplacement de mur pendant le placement manuel : enlève le mur s'il existe, l'ajoute sinon.
     * @return null si c'est fait, sinon le message d'erreur à afficher
     */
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

    /**
     * Démarre la partie Pac-Man préparée sur l'écran de placement.
     * @return null si la partie démarre, sinon le message d'erreur à afficher
     */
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

    /** Relance une partie du même type, avec les mêmes paramètres (et les mêmes murs en Pac-Man) (C6 niveau 2). */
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

    private void demarrerPartie(Partie partie) {
        arreterPartie();
        m_partie = partie;
        m_ecran_jeu = (partie instanceof PartiePacman) ? new EcranPacman(this) : new EcranQuoridor(this);
        m_partie.addObserver(this);
        m_partie.addObserver(m_ecran_jeu);
        m_fenetre.changeEcran(m_ecran_jeu);
        m_partie.commencerPartie();
    }

    /** Détache la partie en cours : les coups de l'ordinateur encore programmés ne feront plus rien. */
    private void arreterPartie() {
        if (m_partie != null) {
            m_partie.removeObserver(this);
            if (m_ecran_jeu != null) m_partie.removeObserver(m_ecran_jeu);
        }
        m_partie = null;
        m_ecran_jeu = null;
    }

    // =====================================================================
    // Actions de la vue pendant la partie
    // =====================================================================

    /** Clic sur la case (ligne, colonne) : tente d'y déplacer le pion du joueur courant. */
    public void clicCase(int ligne, int colonne) {
        if (!humainPeutJouer()) return;
        if (!m_partie.getPlateau().caseValide(ligne, colonne)) return;

        int destination = m_partie.getPlateau().sommet(ligne, colonne).getId();
        String raison = m_partie.raisonDeplacementImpossible(destination);
        if (raison != null) {
            m_ecran_jeu.afficherErreur(raison);
            return;
        }
        m_partie.deplacerPion(destination);
    }

    /** Clic sur l'emplacement de mur (ligne, colonne) : tente d'y poser un mur. */
    public void clicMur(int ligne, int colonne, boolean horizontal) {
        if (!humainPeutJouer()) return;

        String raison = m_partie.raisonMurImpossible(ligne, colonne, horizontal);
        if (raison != null) {
            m_ecran_jeu.afficherErreur(raison);
            return;
        }
        m_partie.poserMur(ligne, colonne, horizontal);
    }

    /** @return true si c'est bien à un humain de jouer ; sinon prévient l'utilisateur. */
    private boolean humainPeutJouer() {
        if (m_partie == null || m_partie.estTerminee()) return false;
        if (m_partie.getJoueurCourant().estOrdinateur()) {
            if (m_ecran_jeu != null) m_ecran_jeu.afficherErreur("Patientez : c'est au tour de l'ordinateur.");
            return false;
        }
        return true;
    }

    // =====================================================================
    // Observateur : enchaîne les tours (ordinateur, joueur bloqué) et la fin de partie
    // =====================================================================

    @Override
    public void partieCommencee(int taille, int nbJoueurs) { }

    @Override
    public void pionDeplace(int idJoueur, int depart, int destination) { }

    @Override
    public void murPose(int ligne, int colonne, boolean horizontal) { }

    @Override
    public void evenement(String description) { }

    @Override
    public void joueurActifChange(int idJoueur) {
        if (m_partie == null || m_partie.estTerminee()) return;
        Joueur courant = m_partie.getJoueurCourant();

        if (courant.estOrdinateur()) {
            plusTard(DELAI_ORDINATEUR_MS, m_partie, () -> m_partie.jouerTourOrdinateur());
        } else if (!m_partie.peutAgir(courant)) {
            // Cas très rare : un humain complètement bloqué passe son tour tout seul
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
     * Lance action après delaiMs millisecondes (javax.swing.Timer : l'action s'exécute dans le thread de Swing),
     * mais seulement si la partie concernée est toujours celle en cours
     * (le joueur a pu revenir au menu ou relancer une partie entre-temps).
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
