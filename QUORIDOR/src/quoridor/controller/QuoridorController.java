package quoridor.controller;

import quoridor.model.jeu.JoueurOrdinateur;
import quoridor.model.jeu.Parametres;
import quoridor.model.jeu.Partie;
import quoridor.model.jeu.PartiePacman;
import quoridor.model.jeu.PartieQuoridor;
import quoridor.model.observer.QuoridorObserver;
import quoridor.view.Ecran.*;

import javax.swing.*;

/**
 * Reçoit les actions de la vue et les traduit en actions sur le modèle.
 * Crée la bonne sous-classe de Partie (PartieQuoridor ou PartiePacman) selon les paramètres.
 */
public class QuoridorController implements QuoridorObserver {

    private Partie m_partie;            // null tant qu'aucune partie n'est lancée
    private EcranMainMenu m_fenetre;
    private Parametres m_derniers_parametres;
    private boolean m_derniers_murs_aleatoires;

    public QuoridorController() {
    }

    /** Relie le contrôleur à la fenêtre principale (appelé depuis Main). */
    public void setFenetre(EcranMainMenu fenetre) {
        m_fenetre = fenetre;
    }

    public Partie getPartie() { return m_partie; }

    // --- Lancement d'une partie ---

    /**
     * Mode classique : crée directement la PartieQuoridor et démarre.
     * Mode Pacman : passe d'abord par l'écran de placement des murs (G2).
     */
    public void lancerPartie(Parametres parametres) {
        m_derniers_parametres = parametres;
        if (parametres.estModePacMan()) {
            m_fenetre.changeEcran(new EcranPlacementMurs(this, parametres));
        } else {
            demarrerPartie(new PartieQuoridor(parametres));
        }
    }

    /** Crée un aperçu de partie Pacman (pour l'écran de placement des murs, G2). */
    public PartiePacman creerApercuPacman(Parametres parametres, boolean mursAleatoires) {
        m_derniers_murs_aleatoires = mursAleatoires;
        return new PartiePacman(parametres, mursAleatoires);
    }

    /** Démarre réellement la partie Pacman construite par l'écran de placement. */
    public void demarrerPartiePacman(PartiePacman partie) {
        demarrerPartie(partie);
    }

    private void demarrerPartie(Partie partie) {
        m_partie = partie;
        EcranDeJeu ecran = (partie instanceof PartiePacman)
                ? new EcranPacman(this)
                : new EcranQuoridor(this);
        m_partie.addObserver(this);
        m_partie.addObserver(ecran);
        m_fenetre.changeEcran(ecran);
        m_partie.commencerPartie();
    }

    // --- Actions de la vue ---

    /** Clic sur la case (ligne, colonne) : tente d'y déplacer le pion du joueur courant. */
    public void clicCase(int ligne, int colonne) {
        if (m_partie == null) return;
        int destination = m_partie.getPlateau().sommet(ligne, colonne).getId();
        m_partie.deplacerPion(destination);
    }

    /** Clic sur l'emplacement de mur (ligne, colonne) : tente d'y poser un mur. */
    public void clicMur(int ligne, int colonne, boolean horizontal) {
        if (m_partie == null) return;
        m_partie.poserMur(ligne, colonne, horizontal);
    }

    /** Relance une partie du même type, avec les mêmes paramètres (C6 niveau 2). */
    public void recommencer() {
        if (m_derniers_parametres == null) return;
        if (m_derniers_parametres.estModePacMan()) {
            demarrerPartie(new PartiePacman(m_derniers_parametres, m_derniers_murs_aleatoires));
        } else {
            demarrerPartie(new PartieQuoridor(m_derniers_parametres));
        }
    }

    /** Retour à l'écran d'accueil. */
    public void retourMenu() {
        m_partie = null;
        m_fenetre.afficherAccueil();
    }

    // --- Observateur : orchestre le tour de l'ordinateur avec un court délai (G3) ---

    @Override
    public void partieCommencee(int taille, int nbJoueurs) { }

    @Override
    public void pionDeplace(int idJoueur, int destination) { }

    @Override
    public void murPose(int ligne, int colonne, boolean horizontal) { }

    @Override
    public void joueurActifChange(int idJoueur) {
        if (m_partie == null || m_partie.estTerminee()) return;
        if (m_partie.getJoueurCourant() instanceof JoueurOrdinateur) {
            Timer minuteur = new Timer(600, e -> m_partie.jouerTourOrdinateur());
            minuteur.setRepeats(false);
            minuteur.start();
        }
    }

    @Override
    public void partieTerminee(String vainqueur) {
        m_fenetre.changeEcran(new EcranFinDePartie(this, vainqueur, m_partie));
    }
}
