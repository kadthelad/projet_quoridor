package quoridor.model.jeu;

import quoridor.model.strategie.pacman.StrategieFantome;
import quoridor.model.strategie.pacman.StrategiePacman;
import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.*;

/**
 * Partie Pac-Man (règles : reglesDuJeu/RegleDuJeu-QuoridorPacman.pdf).
 * Pac-Man est m_joueurs.get(0), les 4 fantômes suivent : le moteur de tours de Partie est réutilisé.
 */
public class PartiePacman extends Partie {

    public static final int NB_MURS_PACMAN = 6;
    public static final int NB_VIES_PACMAN = 3;
    private static final int PORTEE_BONUS = 3;
    private static final String[] NOMS_FANTOMES = {"Blinky", "Pinky", "Inky", "Clyde"};

    private final List<Sommet> m_positions_pac_gommes = new ArrayList<>();
    private final Map<Integer, Sommet> m_positions_depart = new HashMap<>();
    private final List<Integer> m_fantomes_manges = new ArrayList<>();
    private int m_nb_vies_pacman;
    private int m_nb_gommes_prises;
    private int m_nb_gommes_total;
    private int m_nb_pacman_touche;
    private boolean m_bonus_en_cours;
    private boolean m_nouvelle_manche;

    /** Mise en place de la figure A des règles (murs fixes). */
    public PartiePacman(Parametres parametres) {
        super(parametres);
        int taille = parametres.getTaillePlateau();
        int milieu = taille / 2;

        Sommet positionPacman = m_plateau.sommet(milieu, milieu);
        if (parametres.isPacmanOrdinateur()) {
            m_joueurs.add(new JoueurOrdinateur(0, "Pac-Man", positionPacman, new ArrayList<>(), 0, new StrategiePacman()));
        } else {
            m_joueurs.add(new JoueurHumain(0, "Pac-Man", positionPacman, new ArrayList<>(), 0));
        }
        m_positions_depart.put(0, positionPacman);

        // Un fantôme au milieu de chaque bord : bas, droite, gauche, haut
        int[][] departs = { {taille - 1, milieu}, {milieu, taille - 1}, {milieu, 0}, {0, milieu} };
        for (int i = 0; i < departs.length; i++) {
            int id = i + 1;
            Sommet position = m_plateau.sommet(departs[i][0], departs[i][1]);
            if (parametres.isFantomesOrdinateur()) {
                m_joueurs.add(new JoueurOrdinateur(id, NOMS_FANTOMES[i], position, new ArrayList<>(), 0, new StrategieFantome()));
            } else {
                m_joueurs.add(new JoueurHumain(id, NOMS_FANTOMES[i], position, new ArrayList<>(), 0));
            }
            m_positions_depart.put(id, position);
        }

        placerPacGommes(taille);
        placerMursFixes();

        m_nb_vies_pacman = NB_VIES_PACMAN;
        m_nb_gommes_prises = 0;
        m_nb_pacman_touche = 0;
        m_nb_gommes_total = m_positions_pac_gommes.size();
        m_bonus_en_cours = false;
        m_nouvelle_manche = false;
    }

    /** d recentre la disposition 9x9 des règles sur un plateau 11x11. */
    private void placerPacGommes(int taille) {
        int d = (taille - 9) / 2;
        int[][] positions = { {1 + d, 1 + d}, {1 + d, 7 + d}, {7 + d, 1 + d}, {7 + d, 7 + d} };
        for (int i = 0; i < m_parametres.getNbPacGommes() && i < positions.length; i++) {
            m_positions_pac_gommes.add(m_plateau.sommet(positions[i][0], positions[i][1]));
        }
    }

    // --- Placement des 6 murs, possible seulement avant le début de la partie (F1) ---

    /** Les 6 murs de la figure A : {ligne, colonne, 1 = horizontal / 0 = vertical}. */
    public void placerMursFixes() {
        int d = (m_plateau.getTaille() - 9) / 2;
        int[][] murs = { {1, 4, 0}, {2, 1, 1}, {3, 6, 1}, {5, 1, 0}, {6, 6, 0}, {7, 2, 1} };
        List<int[]> liste = new ArrayList<>();
        for (int[] m : murs) {
            liste.add(new int[]{m[0] + d, m[1] + d, m[2]});
        }
        placerMurs(liste);
    }

    public void placerMursAleatoires() {
        viderMurs();
        Random hasard = new Random();
        int taille = m_plateau.getTaille();
        int tentatives = 0;
        while (getNbMursPlaces() < NB_MURS_PACMAN && tentatives < 1000) {
            tentatives++;
            poserMurInitial(hasard.nextInt(taille - 1), hasard.nextInt(taille - 1), hasard.nextBoolean());
        }
    }

    /** Remplace tous les murs par ceux de la liste (pour rejouer avec le même plateau). */
    public void placerMurs(List<int[]> murs) {
        viderMurs();
        for (int[] m : murs) {
            poserMurInitial(m[0], m[1], m[2] == 1);
        }
    }

    public void viderMurs() {
        if (estCommencee()) return;
        m_plateau.retirerTousLesMurs();
    }

    /** @return null si le mur peut être ajouté pendant la mise en place, sinon la raison du refus. */
    public String raisonMurInitialImpossible(int ligne, int colonne, boolean horizontal) {
        if (estCommencee()) return "La partie a commencé : les murs ne bougent plus.";
        if (getNbMursPlaces() >= NB_MURS_PACMAN) return "Il y a déjà " + NB_MURS_PACMAN + " murs (cliquez sur un mur pour l'enlever).";
        if (!m_plateau.emplacementValide(ligne, colonne)) return "Cet emplacement est hors du plateau.";
        if (m_plateau.murChevauche(ligne, colonne, horizontal)) return "Ce mur chevaucherait un autre mur.";
        if (!m_plateau.poserMur(ligne, colonne, horizontal, g -> g.estConnexe())) {
            return "Ce mur fermerait une partie du plateau.";
        }
        m_plateau.retirerMur(ligne, colonne, horizontal);
        return null;
    }

    public boolean poserMurInitial(int ligne, int colonne, boolean horizontal) {
        if (raisonMurInitialImpossible(ligne, colonne, horizontal) != null) return false;
        return m_plateau.poserMur(ligne, colonne, horizontal, g -> g.estConnexe());
    }

    public boolean retirerMurInitial(int ligne, int colonne, boolean horizontal) {
        if (estCommencee()) return false;
        return m_plateau.retirerMur(ligne, colonne, horizontal);
    }

    public int getNbMursPlaces() {
        return m_plateau.getMurs().size();
    }

    /** Pendant la partie, personne ne pose de mur. */
    @Override
    public String raisonMurImpossible(int ligne, int colonne, boolean horizontal) {
        return "En mode Pac-Man, les murs sont fixes.";
    }

    // --- Déplacements (F2, F3) ---

    /**
     * Pac-Man : 2 cases, ou de 1 à 3 cases pendant son bonus.
     * Fantôme : 1 case, 2 s'il voit Pac-Man ; jamais sur une pac-gomme ni sur un autre fantôme.
     */
    @Override
    public List<Sommet> destinationsPossibles(Joueur joueur) {
        if (estMange(joueur)) return new ArrayList<>();
        if (joueur == getPacman()) {
            if (m_bonus_en_cours) return casesAtteignables(joueur.getPosition(), PORTEE_BONUS, true);
            return destinationsPacman(joueur.getPosition());
        }
        int portee = ligneDeMireSurPacman(joueur) ? 2 : 1;
        List<Sommet> resultat = new ArrayList<>();
        for (Sommet s : casesAtteignables(joueur.getPosition(), portee, false)) {
            if (!estPacGomme(s) && fantomeSur(s) == null) resultat.add(s);
        }
        return resultat;
    }

    /** Chemins de 2 cases exactement (il peut tourner) ; il s'arrête net sur une pac-gomme. */
    private List<Sommet> destinationsPacman(Sommet depart) {
        Graphe g = m_plateau.getM_graphe();
        List<Sommet> resultat = new ArrayList<>();
        for (Sommet case1 : g.voisins(depart)) {
            if (fantomeSur(case1) != null) continue;
            if (estPacGomme(case1)) {
                if (!resultat.contains(case1)) resultat.add(case1);
                continue;
            }
            for (Sommet case2 : g.voisins(case1)) {
                if (case2.equals(depart) || fantomeSur(case2) != null) continue;
                if (!resultat.contains(case2)) resultat.add(case2);
            }
        }
        return resultat;
    }

    /**
     * Parcours en largeur limité à porteeMax cases. On peut s'arrêter sur une case "bloquante" sans la
     * traverser : fantômes et pac-gommes pour Pac-Man, Pac-Man pour un fantôme.
     */
    private List<Sommet> casesAtteignables(Sommet depart, int porteeMax, boolean pourPacman) {
        Map<Sommet, Integer> distances = new HashMap<>();
        Deque<Sommet> file = new ArrayDeque<>();
        distances.put(depart, 0);
        file.add(depart);

        while (!file.isEmpty()) {
            Sommet s = file.poll();
            int d = distances.get(s);
            if (d >= porteeMax) continue;
            if (!s.equals(depart)) {
                boolean bloquante = pourPacman
                        ? (fantomeSur(s) != null || estPacGomme(s))
                        : s.equals(getPacman().getPosition());
                if (bloquante) continue;
            }
            for (Sommet voisin : m_plateau.getM_graphe().voisins(s)) {
                if (!distances.containsKey(voisin)) {
                    distances.put(voisin, d + 1);
                    file.add(voisin);
                }
            }
        }

        List<Sommet> resultat = new ArrayList<>(distances.keySet());
        resultat.remove(depart);
        return resultat;
    }

    /** Même ligne ou colonne sans mur entre eux (les autres fantômes ne bloquent pas la vue). */
    public boolean ligneDeMireSurPacman(Joueur fantome) {
        Sommet f = fantome.getPosition();
        Sommet p = getPacman().getPosition();
        Graphe g = m_plateau.getM_graphe();
        int lf = m_plateau.ligne(f), cf = m_plateau.colonne(f);
        int lp = m_plateau.ligne(p), cp = m_plateau.colonne(p);

        if (lf == lp && cf != cp) {
            int pas = cp > cf ? 1 : -1;
            for (int c = cf; c != cp; c += pas) {
                if (!g.existeArete(m_plateau.sommet(lf, c), m_plateau.sommet(lf, c + pas))) return false;
            }
            return true;
        }
        if (cf == cp && lf != lp) {
            int pas = lp > lf ? 1 : -1;
            for (int l = lf; l != lp; l += pas) {
                if (!g.existeArete(m_plateau.sommet(l, cf), m_plateau.sommet(l + pas, cf))) return false;
            }
            return true;
        }
        return false;
    }

    // --- Fin de tour (F4, F5, F6) ---

    @Override
    protected void actionsFinDeTour() {
        Joueur joueur = getJoueurCourant();
        if (joueur == getPacman()) {
            actionsApresPacman();
        } else {
            actionsApresFantome(joueur);
        }
    }

    /** Il mange le fantôme (seulement possible pendant le bonus) ou la pac-gomme où il arrive. */
    private void actionsApresPacman() {
        Sommet position = getPacman().getPosition();
        m_bonus_en_cours = false;

        Joueur fantome = fantomeSur(position);
        if (fantome != null) {
            m_fantomes_manges.add(fantome.getId());
        }

        if (m_positions_pac_gommes.remove(position)) {
            m_nb_gommes_prises++;
            if (!m_positions_pac_gommes.isEmpty()) {
                m_bonus_en_cours = true;
            }
        }
    }

    private void actionsApresFantome(Joueur fantome) {
        if (!fantome.getPosition().equals(getPacman().getPosition())) return;

        m_nb_vies_pacman--;
        m_nb_pacman_touche++;
        if (m_nb_vies_pacman > 0) {
            nouvelleManche();
        }
    }

    /** Tout le monde retourne au départ (même les fantômes mangés) ; les pac-gommes mangées le restent. */
    private void nouvelleManche() {
        for (Joueur j : m_joueurs) {
            j.replacer(m_positions_depart.get(j.getId()));
        }
        m_fantomes_manges.clear();
        m_bonus_en_cours = false;
        m_nouvelle_manche = true;
    }

    /** Pac-Man rejoue pendant son bonus et au début d'une manche ; les fantômes mangés sont sautés. */
    @Override
    protected int indiceJoueurSuivant(int indiceActuel) {
        if (m_nouvelle_manche) {
            m_nouvelle_manche = false;
            return 0;
        }
        if (m_bonus_en_cours) return 0;

        int suivant = indiceActuel;
        do {
            suivant = (suivant + 1) % m_joueurs.size();
        } while (estMange(m_joueurs.get(suivant)));   // s'arrête au plus tard sur Pac-Man (indice 0)
        return suivant;
    }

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

    public Joueur getPacman() { return m_joueurs.get(0); }

    /** Les 4 fantômes, y compris ceux qui ont été mangés. */
    public List<Joueur> getFantomes() { return new ArrayList<>(m_joueurs.subList(1, m_joueurs.size())); }

    public boolean estMange(Joueur joueur) { return m_fantomes_manges.contains(joueur.getId()); }

    /** @return le fantôme (non mangé) sur la case s, ou null. */
    public Joueur fantomeSur(Sommet s) {
        for (int i = 1; i < m_joueurs.size(); i++) {
            Joueur fantome = m_joueurs.get(i);
            if (!estMange(fantome) && fantome.getPosition().equals(s)) return fantome;
        }
        return null;
    }

    public boolean estPacGomme(Sommet s) { return m_positions_pac_gommes.contains(s); }
    public boolean estEnBonus() { return m_bonus_en_cours; }
    public List<Sommet> getPositionsPacGommes() { return m_positions_pac_gommes; }
    public int getNbViesPacman() { return m_nb_vies_pacman; }
    public int getNbGommesPrises() { return m_nb_gommes_prises; }
    public int getNbGommesTotal() { return m_nb_gommes_total; }
    public int getNbPacmanTouche() { return m_nb_pacman_touche; }
}
