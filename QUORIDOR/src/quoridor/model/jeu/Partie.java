package quoridor.model.jeu;

import quoridor.model.observer.QuoridorObserver;
import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;

/**
 * Cœur du modèle : plateau, joueurs, joueur courant, règles et déroulement des tours.
 * Patron de méthode : terminerTour() appelle actionsFinDeTour() et verifierFinDePartie(),
 * redéfinies par PartieQuoridor et PartiePacman.
 */
public abstract class Partie {

    protected final Parametres m_parametres;
    protected final Plateau m_plateau;
    protected List<Joueur> m_joueurs;             // rempli par la sous-classe, 1 à 4 joueurs (+ fantômes en Pacman)
    private final List<QuoridorObserver> m_observers = new ArrayList<>();
    private int m_indice_joueur_courant;
    private boolean m_terminee;

    protected Partie(Parametres parametres) {
        m_parametres = parametres;
        m_plateau = new Plateau(parametres);
        m_joueurs = new ArrayList<>();
        m_indice_joueur_courant = 0;
        m_terminee = false;
    }

    // --- Observateurs ---

    public void addObserver(QuoridorObserver observer) {
        if (!m_observers.contains(observer)) {
            m_observers.add(observer);
        }
    }

    public void removeObserver(QuoridorObserver observer) {
        m_observers.remove(observer);
    }

    // --- Accesseurs ---

    public Plateau getPlateau() { return m_plateau; }

    public Parametres getParametres() { return m_parametres; }

    public List<Joueur> getJoueurs() { return m_joueurs; }

    /** @return le joueur dont c'est le tour */
    public Joueur getJoueurCourant() {
        return m_joueurs.get(m_indice_joueur_courant);
    }

    /** @return true si la partie est finie */
    public boolean estTerminee() {
        return m_terminee;
    }

    // --- Actions ---

    /** Démarre la partie et prévient les observateurs (partieCommencee, joueurActifChange). */
    public void commencerPartie() {
        for (QuoridorObserver o : m_observers) {
            o.partieCommencee(m_plateau.getTaille(), m_joueurs.size());
        }
        notifierJoueurActifChange();
    }

    /**
     * Déplace le pion du joueur courant vers la case numéro destination.
     * @return true si le déplacement est valide et a été fait, false sinon
     */
    public boolean deplacerPion(int destination) {
        if (m_terminee) return false;
        Joueur joueur = getJoueurCourant();
        Sommet dest = new Sommet(destination);

        if (!destinationsPossibles(joueur).contains(dest)) return false;

        joueur.irA(dest);
        for (QuoridorObserver o : m_observers) {
            o.pionDeplace(joueur.getId(), destination);
        }
        terminerTour();
        return true;
    }

    /**
     * Pose un mur pour le joueur courant à l'emplacement (ligne, colonne).
     * @return true si le mur a été posé, false s'il est refusé
     */
    public boolean poserMur(int ligne, int colonne, boolean horizontal) {
        if (m_terminee) return false;
        Joueur joueur = getJoueurCourant();
        if (!joueur.peutPoserMur()) return false;

        boolean ok = m_plateau.poserMur(ligne, colonne, horizontal, this::tousOntUnChemin);
        if (!ok) return false;

        joueur.consommerMur();
        for (QuoridorObserver o : m_observers) {
            o.murPose(ligne, colonne, horizontal);
        }
        terminerTour();
        return true;
    }

    /** Déclenche le coup de l'ordinateur dont c'est le tour (appelé par le contrôleur, avec un délai). */
    public void jouerTourOrdinateur() {
        Joueur courant = getJoueurCourant();
        if (courant instanceof JoueurOrdinateur ordinateur) {
            ordinateur.jouer(this);
        }
    }

    // --- Règles de déplacement (communes : ligne droite, saut par-dessus un adversaire) ---

    /** @return les cases où le joueur peut déplacer son pion ce tour-ci (règles officielles de saut incluses). */
    public List<Sommet> destinationsPossibles(Joueur joueur) {
        List<Sommet> resultat = new ArrayList<>();
        Graphe g = m_plateau.getM_graphe();
        Sommet position = joueur.getPosition();

        for (Sommet voisin : g.voisins(position)) {
            if (!estOccupee(voisin)) {
                resultat.add(voisin);
                continue;
            }
            // Un adversaire est sur la case voisine : on tente de sauter par-dessus
            int dl = m_plateau.ligne(voisin) - m_plateau.ligne(position);
            int dc = m_plateau.colonne(voisin) - m_plateau.colonne(position);
            Sommet derriere = m_plateau.sommetRelatif(voisin, dl, dc);

            if (derriere != null && g.existeArete(voisin, derriere) && !estOccupee(derriere)) {
                resultat.add(derriere); // saut en ligne droite
            } else {
                // Saut en diagonale : les voisins du voisin, autres que la case de départ
                for (Sommet diagonale : g.voisins(voisin)) {
                    if (!diagonale.equals(position) && !estOccupee(diagonale) && !resultat.contains(diagonale)) {
                        resultat.add(diagonale);
                    }
                }
            }
        }
        return resultat;
    }

    protected boolean estOccupee(Sommet s) {
        for (Joueur j : m_joueurs) {
            if (j.getPosition().equals(s)) return true;
        }
        return false;
    }

    /** @return true si chaque joueur a encore un chemin vers une de ses cases de victoire. */
    private boolean tousOntUnChemin(Graphe graphe) {
        for (Joueur j : m_joueurs) {
            boolean ok = false;
            for (Sommet victoire : j.getSommetsVictoire()) {
                if (graphe.existeChemin(j.getPosition(), victoire)) { ok = true; break; }
            }
            if (!ok) return false;
        }
        return true;
    }

    // --- Déroulement d'un tour (patron de méthode) ---

    /**
     * Fin de tour commune aux deux modes : actionsFinDeTour(), puis verifierFinDePartie(),
     * puis passage au joueur suivant et notification des observateurs.
     */
    protected void terminerTour() {
        actionsFinDeTour();

        if (verifierFinDePartie()) {
            m_terminee = true;
            String vainqueur = determinerVainqueur();
            for (QuoridorObserver o : m_observers) {
                o.partieTerminee(vainqueur);
            }
            return;
        }

        m_indice_joueur_courant = (m_indice_joueur_courant + 1) % m_joueurs.size();
        notifierJoueurActifChange();
    }

    private void notifierJoueurActifChange() {
        for (QuoridorObserver o : m_observers) {
            o.joueurActifChange(getJoueurCourant().getId());
        }
    }

    /** Actions propres au mode de jeu à la fin de chaque tour (ex. faire avancer Pacman). */
    protected abstract void actionsFinDeTour();

    /** @return true si la condition de victoire du mode de jeu est remplie */
    protected abstract boolean verifierFinDePartie();

    /** @return le texte annonçant le vainqueur (redéfini par PartiePacman pour les scores). */
    protected String determinerVainqueur() {
        for (Joueur j : m_joueurs) {
            if (j.aGagne()) return j.getNom();
        }
        return "Personne";
    }
}
