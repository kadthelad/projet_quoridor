package quoridor.model.jeu;

import quoridor.model.observer.QuoridorObserver;
import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;

/**
 * Cœur du modèle : plateau, joueurs, joueur courant et déroulement des tours.
 * Patron de méthode : terminerTour() appelle actionsFinDeTour(), verifierFinDePartie()
 * et indiceJoueurSuivant(), redéfinies par PartieQuoridor et PartiePacman.
 */
public abstract class Partie {

    protected final Parametres m_parametres;
    protected final Plateau m_plateau;
    protected List<Joueur> m_joueurs;
    private final List<QuoridorObserver> m_observers = new ArrayList<>();
    private int m_indice_joueur_courant;
    private boolean m_commencee;
    private boolean m_terminee;
    private int m_nb_tours;
    private boolean m_dernier_coup_mur;

    protected Partie(Parametres parametres) {
        if (parametres == null) throw new IllegalArgumentException("Les paramètres ne peuvent pas être null");
        m_parametres = parametres;
        m_plateau = new Plateau(parametres);
        m_joueurs = new ArrayList<>();
        m_indice_joueur_courant = 0;
        m_commencee = false;
        m_terminee = false;
        m_nb_tours = 0;
        m_dernier_coup_mur = false;
    }

    public void addObserver(QuoridorObserver observer) {
        if (observer != null && !m_observers.contains(observer)) {
            m_observers.add(observer);
        }
    }

    public void removeObserver(QuoridorObserver observer) {
        m_observers.remove(observer);
    }

    public Plateau getPlateau() { return m_plateau; }

    public Parametres getParametres() { return m_parametres; }

    public List<Joueur> getJoueurs() { return m_joueurs; }

    public Joueur getJoueurCourant() {
        return m_joueurs.get(m_indice_joueur_courant);
    }

    public boolean estCommencee() { return m_commencee; }

    public boolean estTerminee() { return m_terminee; }

    public int getNbTours() { return m_nb_tours; }

    public boolean dernierCoupEtaitUnMur() { return m_dernier_coup_mur; }

    public void commencerPartie() {
        if (m_commencee) return;
        if (m_joueurs.isEmpty()) throw new IllegalStateException("Aucun joueur dans la partie");
        m_commencee = true;
        for (QuoridorObserver o : copieObservers()) {
            o.partieCommencee(m_plateau.getTaille(), m_joueurs.size());
        }
        notifierJoueurActifChange();
    }

    /** @return null si le joueur courant peut aller sur cette case, sinon la raison du refus. */
    public String raisonDeplacementImpossible(int destination) {
        if (m_terminee) return "La partie est terminée.";
        if (destination < 0 || destination >= m_plateau.getTaille() * m_plateau.getTaille()) {
            return "Cette case n'existe pas.";
        }
        Joueur joueur = getJoueurCourant();
        Sommet dest = new Sommet(destination);
        if (dest.equals(joueur.getPosition())) return "Le pion est déjà sur cette case.";
        if (!destinationsPossibles(joueur).contains(dest)) return "Déplacement impossible.";
        return null;
    }

    /** Déplace le pion du joueur courant. @return false si le déplacement est refusé */
    public boolean deplacerPion(int destination) {
        if (raisonDeplacementImpossible(destination) != null) return false;

        Joueur joueur = getJoueurCourant();
        int depart = joueur.getPosition().getId();
        joueur.irA(new Sommet(destination));
        m_dernier_coup_mur = false;
        for (QuoridorObserver o : copieObservers()) {
            o.pionDeplace(joueur.getId(), depart, destination);
        }
        terminerTour();
        return true;
    }

    /** @return null si le joueur courant peut poser ce mur, sinon la raison du refus. */
    public String raisonMurImpossible(int ligne, int colonne, boolean horizontal) {
        if (m_terminee) return "La partie est terminée.";
        Joueur joueur = getJoueurCourant();
        if (!joueur.peutPoserMur()) return joueur.getNom() + " n'a plus de mur à poser.";
        if (!m_plateau.emplacementValide(ligne, colonne)) return "Cet emplacement est hors du plateau.";
        if (m_plateau.murChevauche(ligne, colonne, horizontal)) return "Ce mur chevaucherait un autre mur.";

        // On pose le mur pour de vrai, puis on l'enlève : le plus simple pour tester les chemins
        if (!m_plateau.poserMur(ligne, colonne, horizontal, this::tousOntUnChemin)) {
            return "Interdit : ce mur enfermerait un joueur.";
        }
        m_plateau.retirerMur(ligne, colonne, horizontal);
        return null;
    }

    /** Pose un mur pour le joueur courant. @return false si le mur est refusé */
    public boolean poserMur(int ligne, int colonne, boolean horizontal) {
        if (raisonMurImpossible(ligne, colonne, horizontal) != null) return false;
        if (!m_plateau.poserMur(ligne, colonne, horizontal, this::tousOntUnChemin)) return false;

        getJoueurCourant().consommerMur();
        m_dernier_coup_mur = true;
        for (QuoridorObserver o : copieObservers()) {
            o.murPose(ligne, colonne, horizontal);
        }
        terminerTour();
        return true;
    }

    /** Le joueur courant ne joue pas ce tour-ci (bloqué) : évite que la partie reste figée. */
    public void passerTour() {
        if (m_terminee || !m_commencee) return;
        terminerTour();
    }

    public boolean peutAgir(Joueur joueur) {
        return joueur.peutPoserMur() || !destinationsPossibles(joueur).isEmpty();
    }

    /** Fait jouer l'ordinateur dont c'est le tour ; s'il n'a rien pu jouer, il passe son tour. */
    public void jouerTourOrdinateur() {
        if (m_terminee || !m_commencee) return;
        if (!(getJoueurCourant() instanceof JoueurOrdinateur ordinateur)) return;

        int toursAvant = m_nb_tours;
        ordinateur.jouer(this);
        if (m_nb_tours == toursAvant && !m_terminee) {
            passerTour();
        }
    }

    /** Cases où le pion peut aller : voisins sans mur, plus les sauts par-dessus un adversaire. */
    public List<Sommet> destinationsPossibles(Joueur joueur) {
        List<Sommet> resultat = new ArrayList<>();
        Graphe g = m_plateau.getM_graphe();
        Sommet position = joueur.getPosition();

        for (Sommet voisin : g.voisins(position)) {
            if (!estOccupee(voisin)) {
                resultat.add(voisin);
                continue;
            }
            // Adversaire sur la case voisine : saut tout droit si la case derrière est libre et sans mur...
            int dl = m_plateau.ligne(voisin) - m_plateau.ligne(position);
            int dc = m_plateau.colonne(voisin) - m_plateau.colonne(position);
            Sommet derriere = m_plateau.sommetRelatif(voisin, dl, dc);

            if (derriere != null && g.existeArete(voisin, derriere) && !estOccupee(derriere)) {
                if (!resultat.contains(derriere)) resultat.add(derriere);
            } else {
                // ...sinon saut en diagonale, à gauche ou à droite de l'adversaire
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

    /** Règle des murs : chaque joueur doit garder un chemin vers une de ses cases de victoire. */
    public boolean tousOntUnChemin(Graphe graphe) {
        for (Joueur j : m_joueurs) {
            if (j.getSommetsVictoire().isEmpty()) continue;
            if (graphe.distanceVersListe(j.getPosition(), j.getSommetsVictoire()) < 0) return false;
        }
        return true;
    }

    /** Fin de tour commune aux deux modes, puis MVC : les observateurs sont prévenus. */
    protected void terminerTour() {
        m_nb_tours++;
        actionsFinDeTour();

        if (verifierFinDePartie()) {
            m_terminee = true;
            String vainqueur = determinerVainqueur();
            for (QuoridorObserver o : copieObservers()) {
                o.partieTerminee(vainqueur);
            }
            return;
        }

        m_indice_joueur_courant = indiceJoueurSuivant(m_indice_joueur_courant);
        notifierJoueurActifChange();
    }

    protected int indiceJoueurSuivant(int indiceActuel) {
        return (indiceActuel + 1) % m_joueurs.size();
    }

    private void notifierJoueurActifChange() {
        for (QuoridorObserver o : copieObservers()) {
            o.joueurActifChange(getJoueurCourant().getId());
        }
    }

    /** Copie : un observateur peut ainsi se retirer pendant une notification. */
    private List<QuoridorObserver> copieObservers() {
        return new ArrayList<>(m_observers);
    }

    protected abstract void actionsFinDeTour();

    protected abstract boolean verifierFinDePartie();

    protected String determinerVainqueur() {
        for (Joueur j : m_joueurs) {
            if (j.aGagne()) return j.getNom();
        }
        return "Personne";
    }
}
