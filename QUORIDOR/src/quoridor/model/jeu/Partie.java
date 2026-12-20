package quoridor.model.jeu;

import quoridor.model.observer.QuoridorObserver;
import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.ArrayList;
import java.util.List;

/**
 * Cœur du modèle : plateau, joueurs, joueur courant, règles et déroulement des tours.
 * Patron de méthode : terminerTour() appelle actionsFinDeTour(), verifierFinDePartie()
 * et indiceJoueurSuivant(), que PartieQuoridor et PartiePacman peuvent redéfinir.
 */
public abstract class Partie {

    protected final Parametres m_parametres;
    protected final Plateau m_plateau;
    protected List<Joueur> m_joueurs;             // rempli par la sous-classe, 2 à 4 joueurs (Pac-Man + 4 fantômes en Pacman)
    private final List<QuoridorObserver> m_observers = new ArrayList<>();
    private int m_indice_joueur_courant;
    private boolean m_commencee;
    private boolean m_terminee;
    private int m_nb_tours;                       // nombre de tours terminés (sert à vérifier qu'un ordinateur a bien joué)
    private boolean m_dernier_coup_mur;           // true si le dernier coup joué était un mur (utile à StrategieImitation)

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

    // --- Observateurs ---

    public void addObserver(QuoridorObserver observer) {
        if (observer != null && !m_observers.contains(observer)) {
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

    /** @return true si la partie a été lancée avec commencerPartie() */
    public boolean estCommencee() { return m_commencee; }

    /** @return true si la partie est finie */
    public boolean estTerminee() {
        return m_terminee;
    }

    public int getNbTours() { return m_nb_tours; }

    /** @return true si le dernier coup joué (par n'importe quel joueur) était la pose d'un mur. */
    public boolean dernierCoupEtaitUnMur() { return m_dernier_coup_mur; }

    // --- Actions ---

    /** Démarre la partie et prévient les observateurs (partieCommencee, joueurActifChange). */
    public void commencerPartie() {
        if (m_commencee) return;          // on ne démarre pas deux fois la même partie
        if (m_joueurs.isEmpty()) throw new IllegalStateException("Aucun joueur dans la partie");
        m_commencee = true;
        for (QuoridorObserver o : copieObservers()) {
            o.partieCommencee(m_plateau.getTaille(), m_joueurs.size());
        }
        notifierJoueurActifChange();
    }

    /**
     * @return null si le joueur courant peut aller sur la case destination,
     *         sinon une phrase qui explique pourquoi ce n'est pas possible (affichée par la vue).
     */
    public String raisonDeplacementImpossible(int destination) {
        if (m_terminee) return "La partie est terminée.";
        if (destination < 0 || destination >= m_plateau.getTaille() * m_plateau.getTaille()) {
            return "Cette case n'existe pas.";
        }
        Joueur joueur = getJoueurCourant();
        Sommet dest = new Sommet(destination);
        if (dest.equals(joueur.getPosition())) return "Le pion est déjà sur cette case.";
        if (!destinationsPossibles(joueur).contains(dest)) {
            return "Déplacement impossible : choisissez une des cases en surbrillance.";
        }
        return null;
    }

    /**
     * Déplace le pion du joueur courant vers la case numéro destination.
     * @return true si le déplacement est valide et a été fait, false sinon
     */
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

    /**
     * @return null si le joueur courant peut poser ce mur,
     *         sinon une phrase qui explique pourquoi ce n'est pas possible.
     */
    public String raisonMurImpossible(int ligne, int colonne, boolean horizontal) {
        if (m_terminee) return "La partie est terminée.";
        Joueur joueur = getJoueurCourant();
        if (!joueur.peutPoserMur()) return joueur.getNom() + " n'a plus de mur à poser.";
        if (!m_plateau.emplacementValide(ligne, colonne)) return "Cet emplacement de mur est hors du plateau.";
        if (m_plateau.murChevauche(ligne, colonne, horizontal)) return "Ce mur chevaucherait ou croiserait un autre mur.";

        // On essaie le mur pour de vrai, puis on l'enlève : c'est le plus simple pour vérifier les chemins
        if (!m_plateau.poserMur(ligne, colonne, horizontal, this::tousOntUnChemin)) {
            return "Interdit : ce mur enfermerait un joueur (il doit toujours rester un chemin).";
        }
        m_plateau.retirerMur(ligne, colonne, horizontal);
        return null;
    }

    /**
     * Pose un mur pour le joueur courant à l'emplacement (ligne, colonne).
     * @return true si le mur a été posé, false s'il est refusé
     */
    public boolean poserMur(int ligne, int colonne, boolean horizontal) {
        if (raisonMurImpossible(ligne, colonne, horizontal) != null) return false;

        Joueur joueur = getJoueurCourant();
        boolean ok = m_plateau.poserMur(ligne, colonne, horizontal, this::tousOntUnChemin);
        if (!ok) return false;   // ne devrait pas arriver : déjà vérifié juste au-dessus

        joueur.consommerMur();
        m_dernier_coup_mur = true;
        for (QuoridorObserver o : copieObservers()) {
            o.murPose(ligne, colonne, horizontal);
        }
        terminerTour();
        return true;
    }

    /**
     * Le joueur courant ne joue pas ce tour-ci (il est bloqué, ou l'ordinateur n'a trouvé aucun coup).
     * Évite que la partie reste bloquée pour toujours.
     */
    public void passerTour() {
        if (m_terminee || !m_commencee) return;
        notifierEvenement(getJoueurCourant().getNom() + " ne peut pas jouer et passe son tour.");
        terminerTour();
    }

    /** @return true si le joueur peut faire au moins une action (se déplacer, ou poser un mur). */
    public boolean peutAgir(Joueur joueur) {
        return joueur.peutPoserMur() || !destinationsPossibles(joueur).isEmpty();
    }

    /**
     * Déclenche le coup de l'ordinateur dont c'est le tour (appelé par le contrôleur, avec un délai).
     * Sécurité : si la stratégie n'a rien joué, le tour est passé (sinon la partie serait bloquée).
     */
    public void jouerTourOrdinateur() {
        if (m_terminee || !m_commencee) return;
        Joueur courant = getJoueurCourant();
        if (!(courant instanceof JoueurOrdinateur ordinateur)) return;

        int toursAvant = m_nb_tours;
        ordinateur.jouer(this);
        if (m_nb_tours == toursAvant && !m_terminee) {
            passerTour();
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
                if (!resultat.contains(derriere)) resultat.add(derriere); // saut en ligne droite
            } else {
                // Mur (ou bord, ou autre pion) derrière : saut en diagonale, à droite ou à gauche du pion sauté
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
    public boolean tousOntUnChemin(Graphe graphe) {
        for (Joueur j : m_joueurs) {
            if (j.getSommetsVictoire().isEmpty()) continue;   // pas d'objectif à atteindre (mode Pac-Man)
            if (graphe.distanceVersListe(j.getPosition(), j.getSommetsVictoire()) < 0) return false;
        }
        return true;
    }

    // --- Déroulement d'un tour (patron de méthode) ---

    /**
     * Fin de tour commune aux deux modes : actionsFinDeTour(), puis verifierFinDePartie(),
     * puis passage au joueur suivant et notification des observateurs.
     */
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

    /** @return l'indice du joueur qui joue après indiceActuel (par défaut : le suivant dans la liste). */
    protected int indiceJoueurSuivant(int indiceActuel) {
        return (indiceActuel + 1) % m_joueurs.size();
    }

    private void notifierJoueurActifChange() {
        for (QuoridorObserver o : copieObservers()) {
            o.joueurActifChange(getJoueurCourant().getId());
        }
    }

    /** Prévient les observateurs d'un événement particulier (texte affiché par la vue). */
    protected void notifierEvenement(String description) {
        for (QuoridorObserver o : copieObservers()) {
            o.evenement(description);
        }
    }

    /** Copie de la liste : un observateur peut ainsi se retirer pendant une notification sans erreur. */
    private List<QuoridorObserver> copieObservers() {
        return new ArrayList<>(m_observers);
    }

    /** Actions propres au mode de jeu à la fin de chaque tour (ex. faire manger une pac-gomme). */
    protected abstract void actionsFinDeTour();

    /** @return true si la condition de victoire du mode de jeu est remplie */
    protected abstract boolean verifierFinDePartie();

    /** @return le texte annonçant le vainqueur (redéfini par PartiePacman). */
    protected String determinerVainqueur() {
        for (Joueur j : m_joueurs) {
            if (j.aGagne()) return j.getNom();
        }
        return "Personne";
    }
}
