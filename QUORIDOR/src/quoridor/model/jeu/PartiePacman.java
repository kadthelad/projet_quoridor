package quoridor.model.jeu;

import quoridor.utils.Math.Sommet;

import java.util.*;

/**
 * Partie en mode Pacman : Pacman (joueurs.get(0)) et les fantômes (le reste de la liste) sont
 * des Joueur comme en mode classique, ce qui permet de réutiliser le moteur de tours de Partie.
 * Pac-gommes, vies et scores sont propres à ce mode.
 */
public class PartiePacman extends Partie {

    private final List<Sommet> m_positions_pac_gommes = new ArrayList<>();
    private final Map<Integer, Sommet> m_positions_depart = new HashMap<>();
    private int m_nb_vies_pacman;
    private int m_nb_gommes_prises;                // score de Pacman
    private int m_nb_gommes_total;
    private int m_nb_pacman_touche;                // score des fantômes

    /** @param mursAleatoires true pour un placement aléatoire des 6 murs (F1 niveau 2), false pour le placement fixe (niveau 1). */
    public PartiePacman(Parametres parametres, boolean mursAleatoires) {
        super(parametres);
        int taille = parametres.getTaillePlateau();

        Sommet positionPacman = m_plateau.sommet(taille / 2, taille / 2);
        m_joueurs.add(new JoueurHumain(0, "Pac-Man", positionPacman, new ArrayList<>(), 0));
        m_positions_depart.put(0, positionPacman);

        int[][] coins = { {0, 0}, {0, taille - 1}, {taille - 1, 0}, {taille - 1, taille - 1} };
        for (int i = 0; i < coins.length; i++) {
            int id = i + 1;
            Sommet position = m_plateau.sommet(coins[i][0], coins[i][1]);
            m_joueurs.add(new JoueurOrdinateur(id, "Fantôme " + id, position, new ArrayList<>(), 0, new StrategieFantome()));
            m_positions_depart.put(id, position);
        }

        placerMurs(taille, mursAleatoires);
        placerPacGommes(parametres.getNbPacGommes(), taille);

        m_nb_vies_pacman = 3;
        m_nb_gommes_prises = 0;
        m_nb_pacman_touche = 0;
        m_nb_gommes_total = m_positions_pac_gommes.size();
    }

    // --- Mise en place (F1, pac-gommes) ---

    private void placerMurs(int taille, boolean aleatoire) {
        if (aleatoire) {
            placerMursAleatoires(taille);
        } else {
            for (int[] m : emplacementsFixes(taille)) {
                m_plateau.poserMur(m[0], m[1], m[2] == 1, g -> true);
            }
        }
    }

    /** F1 niveau 1 : 6 emplacements fixes, répartis symétriquement quelle que soit la taille du plateau. */
    private List<int[]> emplacementsFixes(int taille) {
        int q = Math.max(1, taille / 4);
        int milieu = taille / 2;
        int tq = taille - 2 - q;
        List<int[]> murs = new ArrayList<>();
        murs.add(new int[]{q, q, 1});
        murs.add(new int[]{q, tq, 0});
        murs.add(new int[]{milieu, q, 0});
        murs.add(new int[]{milieu, tq, 1});
        murs.add(new int[]{tq, q, 1});
        murs.add(new int[]{tq, tq, 0});
        return murs;
    }

    /** F1 niveau 2 : 6 emplacements tirés au sort, en respectant les règles de pose (pas de chevauchement). */
    private void placerMursAleatoires(int taille) {
        Random rnd = new Random();
        int poses = 0, tentatives = 0;
        while (poses < 6 && tentatives < 500) {
            tentatives++;
            int l = rnd.nextInt(taille - 1);
            int c = rnd.nextInt(taille - 1);
            boolean horizontal = rnd.nextBoolean();
            if (m_plateau.poserMur(l, c, horizontal, g -> true)) poses++;
        }
    }

    private void placerPacGommes(int nb, int taille) {
        Random rnd = new Random();
        Set<Sommet> occupees = new HashSet<>();
        for (Joueur j : m_joueurs) occupees.add(j.getPosition());

        int tentatives = 0;
        while (m_positions_pac_gommes.size() < nb && tentatives < 2000) {
            tentatives++;
            Sommet s = m_plateau.sommet(rnd.nextInt(taille), rnd.nextInt(taille));
            if (!occupees.contains(s) && !m_positions_pac_gommes.contains(s)) {
                m_positions_pac_gommes.add(s);
            }
        }
    }

    // --- Déplacements (F2, F3) : Pacman et les fantômes avancent de plusieurs cases ---

    /**
     * Portée de déplacement de joueur ce tour-ci :
     * Pacman avance de 2 cases (3 si la case visée contient une Pac-gomme, F2),
     * un fantôme avance de 1 case, ou 2 s'il a Pacman en ligne de mire (F3).
     */
    @Override
    public List<Sommet> destinationsPossibles(Joueur joueur) {
        boolean estPacman = (joueur == getPacman());
        int porteeMax = estPacman ? 3 : (ligneDeMireSurPacman(joueur) ? 2 : 1);

        Map<Sommet, Integer> distances = distances(joueur.getPosition(), porteeMax);
        List<Sommet> resultat = new ArrayList<>();
        for (Map.Entry<Sommet, Integer> entree : distances.entrySet()) {
            Sommet s = entree.getKey();
            int d = entree.getValue();
            if (d == 0) continue;
            if (estPacman) {
                if (d <= 2 || (d == 3 && m_positions_pac_gommes.contains(s))) resultat.add(s);
            } else if (d <= porteeMax) {
                resultat.add(s);
            }
        }
        return resultat;
    }

    /** Distances (en nombre de cases, en respectant les murs) depuis départ, limitées à profondeurMax. */
    private Map<Sommet, Integer> distances(Sommet depart, int profondeurMax) {
        Map<Sommet, Integer> distances = new HashMap<>();
        Deque<Sommet> file = new ArrayDeque<>();
        distances.put(depart, 0);
        file.add(depart);
        while (!file.isEmpty()) {
            Sommet s = file.poll();
            int d = distances.get(s);
            if (d >= profondeurMax) continue;
            for (Sommet voisin : m_plateau.getM_graphe().voisins(s)) {
                if (!distances.containsKey(voisin)) {
                    distances.put(voisin, d + 1);
                    file.add(voisin);
                }
            }
        }
        return distances;
    }

    /** F3 niveau 2 : le fantôme a Pacman en ligne de mire s'ils partagent une ligne ou une colonne sans mur entre eux. */
    private boolean ligneDeMireSurPacman(Joueur fantome) {
        Sommet f = fantome.getPosition();
        Sommet p = getPacman().getPosition();
        int lf = m_plateau.ligne(f), cf = m_plateau.colonne(f);
        int lp = m_plateau.ligne(p), cp = m_plateau.colonne(p);

        if (lf == lp && cf != cp) {
            int pas = cp > cf ? 1 : -1;
            for (int c = cf; c != cp; c += pas) {
                if (!m_plateau.getM_graphe().existeArete(m_plateau.sommet(lf, c), m_plateau.sommet(lf, c + pas))) return false;
            }
            return true;
        }
        if (cf == cp && lf != lp) {
            int pas = lp > lf ? 1 : -1;
            for (int l = lf; l != lp; l += pas) {
                if (!m_plateau.getM_graphe().existeArete(m_plateau.sommet(l, cf), m_plateau.sommet(l + pas, cf))) return false;
            }
            return true;
        }
        return false;
    }

    // --- Fin de tour (F4, F5) ---

    /** Fait manger les Pac-gommes et gère les collisions Pacman/fantôme. */
    @Override
    protected void actionsFinDeTour() {
        Sommet positionPacman = getPacman().getPosition();

        if (m_positions_pac_gommes.remove(positionPacman)) {
            m_nb_gommes_prises++;
        }

        for (int i = m_joueurs.size() - 1; i >= 1; i--) {
            Joueur fantome = m_joueurs.get(i);
            if (fantome.getPosition().equals(positionPacman)) {
                m_joueurs.remove(i);     // F4 niveau 1 : le fantôme est mangé
                m_nb_pacman_touche++;
                m_nb_vies_pacman--;      // F5 niveau 1 : Pacman perd une vie
                reinitialiserPositions(); // F5 niveau 2 : le plateau est réinitialisé, sauf les Pac-gommes
                break;
            }
        }
    }

    private void reinitialiserPositions() {
        for (Joueur j : m_joueurs) {
            j.irA(m_positions_depart.get(j.getId()));
        }
    }

    /** F6 niveau 2 : victoire de Pacman s'il a mangé toutes les gommes, des fantômes s'il n'a plus de vies. */
    @Override
    protected boolean verifierFinDePartie() {
        return m_positions_pac_gommes.isEmpty() || m_nb_vies_pacman <= 0;
    }

    @Override
    protected String determinerVainqueur() {
        if (m_nb_vies_pacman <= 0) {
            return "Les fantômes";
        }
        return "Pac-Man";
    }

    // --- Accesseurs pour la vue (G3) ---

    public Joueur getPacman() { return m_joueurs.get(0); }
    public List<Joueur> getFantomes() { return m_joueurs.subList(1, m_joueurs.size()); }
    public List<Sommet> getPositionsPacGommes() { return m_positions_pac_gommes; }
    public int getNbViesPacman() { return m_nb_vies_pacman; }
    public int getNbGommesPrises() { return m_nb_gommes_prises; }
    public int getNbGommesTotal() { return m_nb_gommes_total; }
    public int getNbPacmanTouche() { return m_nb_pacman_touche; }
}
