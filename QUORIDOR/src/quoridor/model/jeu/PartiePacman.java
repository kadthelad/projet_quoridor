package quoridor.model.jeu;

import quoridor.utils.Math.Graphe;
import quoridor.utils.Math.Sommet;

import java.util.*;

/**
 * Partie en mode Pac-Man (règles : reglesDuJeu/RegleDuJeu-QuoridorPacman.pdf).
 * Pac-Man (joueurs.get(0)) et les 4 fantômes (le reste de la liste) sont des Joueur comme en mode
 * classique, ce qui permet de réutiliser le moteur de tours de Partie.
 * Pac-gommes, vies, fantômes mangés et scores sont propres à ce mode.
 */
public class PartiePacman extends Partie {

    public static final int NB_MURS_PACMAN = 6;
    public static final int NB_VIES_PACMAN = 3;
    private static final int PORTEE_BONUS = 3;              // cases en plus après une pac-gomme (F2 niveau 2)
    private static final String[] NOMS_FANTOMES = {"Blinky", "Pinky", "Inky", "Clyde"};

    private final List<Sommet> m_positions_pac_gommes = new ArrayList<>();
    private final Map<Integer, Sommet> m_positions_depart = new HashMap<>();
    private final List<Integer> m_fantomes_manges = new ArrayList<>();   // id des fantômes mangés pendant la manche
    private int m_nb_vies_pacman;
    private int m_nb_gommes_prises;                // score de Pac-Man
    private int m_nb_gommes_total;
    private int m_nb_pacman_touche;                // score des fantômes
    private boolean m_bonus_en_cours;              // Pac-Man vient de manger une pac-gomme : il rejoue
    private boolean m_nouvelle_manche;             // Pac-Man vient d'être attrapé : il rejoue en premier

    /** Crée la partie avec la mise en place des règles (figure A) : murs fixes (F1 niveau 1). */
    public PartiePacman(Parametres parametres) {
        super(parametres);
        int taille = parametres.getTaillePlateau();
        int milieu = taille / 2;

        // Pac-Man au centre
        Sommet positionPacman = m_plateau.sommet(milieu, milieu);
        if (parametres.isPacmanOrdinateur()) {
            m_joueurs.add(new JoueurOrdinateur(0, "Pac-Man", positionPacman, new ArrayList<>(), 0, new StrategiePacman()));
        } else {
            m_joueurs.add(new JoueurHumain(0, "Pac-Man", positionPacman, new ArrayList<>(), 0));
        }
        m_positions_depart.put(0, positionPacman);

        // Les 4 fantômes au milieu de chaque bord : bas, droite, gauche, haut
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

    // --- Mise en place : pac-gommes ---

    /** Les 4 super pac-gommes près des coins (figure A), recentrées sur un plateau 11x11. */
    private void placerPacGommes(int taille) {
        int d = (taille - 9) / 2;   // 0 en 9x9, 1 en 11x11
        int[][] positions = { {1 + d, 1 + d}, {1 + d, 7 + d}, {7 + d, 1 + d}, {7 + d, 7 + d} };
        for (int i = 0; i < m_parametres.getNbPacGommes() && i < positions.length; i++) {
            m_positions_pac_gommes.add(m_plateau.sommet(positions[i][0], positions[i][1]));
        }
    }

    // --- Mise en place : les 6 murs (F1), modifiables uniquement avant le début de la partie ---

    /** F1 niveau 1 : les 6 murs de la figure A des règles ({ligne, colonne, 1 = horizontal / 0 = vertical}). */
    public void placerMursFixes() {
        int d = (m_plateau.getTaille() - 9) / 2;
        int[][] murs = { {1, 4, 0}, {2, 1, 1}, {3, 6, 1}, {5, 1, 0}, {6, 6, 0}, {7, 2, 1} };
        List<int[]> liste = new ArrayList<>();
        for (int[] m : murs) {
            liste.add(new int[]{m[0] + d, m[1] + d, m[2]});
        }
        placerMurs(liste);
    }

    /** F1 niveau 2 : 6 murs tirés au sort, en respectant les règles de pose. */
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

    /** Remplace tous les murs par ceux de la liste (sert à "Recommencer" avec le même plateau). */
    public void placerMurs(List<int[]> murs) {
        viderMurs();
        for (int[] m : murs) {
            poserMurInitial(m[0], m[1], m[2] == 1);
        }
    }

    /** F1 niveau 3 : on part d'un plateau vide pour placer les murs à la main. */
    public void viderMurs() {
        if (estCommencee()) return;
        m_plateau.retirerTousLesMurs();
    }

    /** @return null si le mur peut être ajouté pendant la mise en place, sinon la raison du refus. */
    public String raisonMurInitialImpossible(int ligne, int colonne, boolean horizontal) {
        if (estCommencee()) return "La partie a commencé : les murs ne bougent plus.";
        if (getNbMursPlaces() >= NB_MURS_PACMAN) return "Il y a déjà " + NB_MURS_PACMAN + " murs (cliquez sur un mur pour l'enlever).";
        if (!m_plateau.emplacementValide(ligne, colonne)) return "Cet emplacement est hors du plateau.";
        if (m_plateau.murChevauche(ligne, colonne, horizontal)) return "Ce mur chevaucherait ou croiserait un autre mur.";
        if (!m_plateau.poserMur(ligne, colonne, horizontal, g -> g.estConnexe())) {
            return "Ce mur fermerait une partie du plateau.";
        }
        m_plateau.retirerMur(ligne, colonne, horizontal);   // ce n'était qu'un essai
        return null;
    }

    /** Ajoute un mur pendant la mise en place. @return true si le mur a été posé */
    public boolean poserMurInitial(int ligne, int colonne, boolean horizontal) {
        if (raisonMurInitialImpossible(ligne, colonne, horizontal) != null) return false;
        return m_plateau.poserMur(ligne, colonne, horizontal, g -> g.estConnexe());
    }

    /** Enlève un mur pendant la mise en place. @return true si un mur a été enlevé */
    public boolean retirerMurInitial(int ligne, int colonne, boolean horizontal) {
        if (estCommencee()) return false;
        return m_plateau.retirerMur(ligne, colonne, horizontal);
    }

    public int getNbMursPlaces() {
        return m_plateau.getMurs().size();
    }

    /** En mode Pac-Man, personne ne pose de mur pendant la partie. */
    @Override
    public String raisonMurImpossible(int ligne, int colonne, boolean horizontal) {
        return "En mode Pac-Man, les murs sont fixes : on ne peut que se déplacer.";
    }

    // --- Déplacements (F2, F3) ---

    /**
     * Pac-Man : exactement 2 cases (il peut tourner), il s'arrête sur une pac-gomme (F2 niveau 1).
     *           Après une pac-gomme : bonus de 1 à 3 cases, et il peut manger un fantôme (F2 niveau 2, F4).
     * Fantôme : 1 case, ou jusqu'à 2 s'il voit Pac-Man en ligne droite (F3) ;
     *           il ne peut pas s'arrêter sur une pac-gomme ni sur un autre fantôme.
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

    /** Déplacement normal de Pac-Man : chemins de 2 cases exactement, arrêt immédiat sur une pac-gomme. */
    private List<Sommet> destinationsPacman(Sommet depart) {
        Graphe g = m_plateau.getM_graphe();
        List<Sommet> resultat = new ArrayList<>();
        for (Sommet case1 : g.voisins(depart)) {
            if (fantomeSur(case1) != null) continue;          // il ne traverse pas un fantôme
            if (estPacGomme(case1)) {                         // il s'arrête pour la manger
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
     * Parcours en largeur limité à porteeMax cases, en respectant les murs.
     * On peut s'arrêter sur une case "bloquante" mais pas la traverser :
     * pour Pac-Man (bonus) ce sont les fantômes et les pac-gommes, pour un fantôme c'est Pac-Man.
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

    /** F3 niveau 2 : le fantôme voit Pac-Man s'ils sont sur la même ligne ou colonne sans mur entre eux. */
    public boolean ligneDeMireSurPacman(Joueur fantome) {
        Sommet f = fantome.getPosition();
        Sommet p = getPacman().getPosition();
        Graphe g = m_plateau.getM_graphe();
        int lf = m_plateau.ligne(f), cf = m_plateau.colonne(f);
        int lp = m_plateau.ligne(p), cp = m_plateau.colonne(p);

        // Les autres fantômes ne bloquent pas la vue, seuls les murs la bloquent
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

    // --- Fin de tour (F4, F5) ---

    @Override
    protected void actionsFinDeTour() {
        Joueur joueur = getJoueurCourant();
        if (joueur == getPacman()) {
            actionsApresPacman();
        } else {
            actionsApresFantome(joueur);
        }
    }

    /** Pac-Man mange le fantôme (pendant son bonus) ou la pac-gomme sur laquelle il arrive. */
    private void actionsApresPacman() {
        Sommet position = getPacman().getPosition();
        m_bonus_en_cours = false;

        Joueur fantome = fantomeSur(position);   // possible seulement pendant le bonus
        if (fantome != null) {
            m_fantomes_manges.add(fantome.getId());     // F4 niveau 1 : le fantôme est éliminé
            notifierEvenement("Pac-Man a mangé " + fantome.getNom() + " !");
        }

        if (m_positions_pac_gommes.remove(position)) {
            m_nb_gommes_prises++;
            if (!m_positions_pac_gommes.isEmpty()) {
                m_bonus_en_cours = true;                // F2 niveau 2 : il rejoue tout de suite
                notifierEvenement("Super pac-gomme ! Pac-Man rejoue (1 à 3 cases) et peut manger un fantôme.");
            }
        }
    }

    /** Un fantôme qui arrive sur Pac-Man lui fait perdre une vie (F5). */
    private void actionsApresFantome(Joueur fantome) {
        if (!fantome.getPosition().equals(getPacman().getPosition())) return;

        m_nb_vies_pacman--;
        m_nb_pacman_touche++;
        notifierEvenement(fantome.getNom() + " attrape Pac-Man ! Vies restantes : " + m_nb_vies_pacman + ".");
        if (m_nb_vies_pacman > 0) {
            nouvelleManche();
        }
    }

    /** F5 niveau 2 : tout le monde retourne au départ (même les fantômes mangés), les pac-gommes mangées le restent. */
    private void nouvelleManche() {
        for (Joueur j : m_joueurs) {
            j.replacer(m_positions_depart.get(j.getId()));
        }
        m_fantomes_manges.clear();
        m_bonus_en_cours = false;
        m_nouvelle_manche = true;
    }

    /** Pac-Man rejoue pendant son bonus et au début d'une manche ; les fantômes mangés passent leur tour. */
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
        } while (estMange(m_joueurs.get(suivant)));   // Pac-Man (indice 0) n'est jamais "mangé" : la boucle s'arrête
        return suivant;
    }

    /** F6 niveau 2 : victoire de Pac-Man s'il a mangé toutes les gommes, des fantômes s'il n'a plus de vies. */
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

    // --- Accesseurs (vue, stratégies, tests) ---

    public Joueur getPacman() { return m_joueurs.get(0); }

    /** @return les 4 fantômes, y compris ceux qui ont été mangés (voir estMange). */
    public List<Joueur> getFantomes() { return new ArrayList<>(m_joueurs.subList(1, m_joueurs.size())); }

    /** @return true si ce fantôme a été mangé et attend la prochaine manche. */
    public boolean estMange(Joueur joueur) { return m_fantomes_manges.contains(joueur.getId()); }

    /** @return le fantôme (non mangé) qui est sur la case s, ou null. */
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
