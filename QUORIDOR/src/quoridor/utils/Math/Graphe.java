package quoridor.utils.Math;

import java.util.*;

public class Graphe {

    private final Map<Sommet, List<Arete>> m_adjacence = new LinkedHashMap<>();

    // --- Sommets ---

    public boolean ajouterSommet(Sommet s) {
        if (m_adjacence.containsKey(s)) return false;
        m_adjacence.put(s, new ArrayList<>());
        return true;
    }

    public void supprimerSommet(Sommet s) {
        List<Arete> aretes = m_adjacence.get(s);
        if (aretes == null) return;

        for (Arete e : new ArrayList<>(aretes)) {
            m_adjacence.get(e.autre(s)).remove(e);
        }
        m_adjacence.remove(s);
    }

    public boolean contient(Sommet s) {
        return m_adjacence.containsKey(s);
    }

    public List<Sommet> getSommets() {
        return new ArrayList<>(m_adjacence.keySet());
    }

    // --- Arêtes ---

    public boolean ajouterArete(Sommet a, Sommet b) {
        if (!contient(a) || !contient(b)) {
            throw new IllegalArgumentException("Sommet absent du graphe");
        }
        if (a.equals(b)) {
            throw new IllegalArgumentException("Les boucles ne sont pas autorisées");
        }
        Arete e = new Arete(a, b);
        if (m_adjacence.get(a).contains(e)) return false; // List.contains utilise equals
        m_adjacence.get(a).add(e);
        m_adjacence.get(b).add(e);
        return true;
    }

    public boolean supprimerArete(Sommet a, Sommet b) {
        if (!contient(a) || !contient(b)) return false;
        Arete e = new Arete(a, b);
        boolean retiree = m_adjacence.get(a).remove(e);
        m_adjacence.get(b).remove(e);
        return retiree;
    }

    public boolean existeArete(Sommet a, Sommet b) {
        return contient(a) && m_adjacence.get(a).contains(new Arete(a, b));
    }

    /** Chaque arête est stockée dans les listes de ses deux extrémités : on ne la prend que côté A. */
    public List<Arete> getAretes() {
        List<Arete> toutes = new ArrayList<>();
        for (Map.Entry<Sommet, List<Arete>> entry : m_adjacence.entrySet()) {
            for (Arete e : entry.getValue()) {
                if (e.getA().equals(entry.getKey())) toutes.add(e);
            }
        }
        return toutes;
    }

    // --- Voisinage ---

    public List<Sommet> voisins(Sommet s) {
        List<Sommet> res = new ArrayList<>();
        for (Arete e : m_adjacence.getOrDefault(s, List.of())) {
            res.add(e.autre(s));
        }
        return res;
    }

    public int degre(Sommet s) {
        return m_adjacence.getOrDefault(s, List.of()).size();
    }

    // --- Parcours ---

    /** Plus court chemin en nombre d'arêtes (BFS). Liste vide s'il n'y a pas de chemin. */
    public List<Sommet> plusCourtChemin(Sommet depart, Sommet arrivee) {
        if (!contient(depart) || !contient(arrivee)) return List.of();

        Map<Sommet, Sommet> parent = new HashMap<>();
        Deque<Sommet> file = new ArrayDeque<>();
        parent.put(depart, null);
        file.add(depart);

        while (!file.isEmpty()) {
            Sommet courant = file.poll();
            if (courant.equals(arrivee)) break;
            for (Sommet v : voisins(courant)) {
                if (!parent.containsKey(v)) {
                    parent.put(v, courant);
                    file.add(v);
                }
            }
        }

        if (!parent.containsKey(arrivee)) return List.of();

        LinkedList<Sommet> chemin = new LinkedList<>();
        for (Sommet s = arrivee; s != null; s = parent.get(s)) {
            chemin.addFirst(s);
        }
        return chemin;
    }

    public boolean existeChemin(Sommet depart, Sommet arrivee) {
        return !plusCourtChemin(depart, arrivee).isEmpty();
    }

    /**
     * Plus court chemin (BFS) entre depart et le plus proche des sommets de la liste arrivees.
     * Un seul parcours suffit : on s'arrête dès qu'on tombe sur un sommet de la liste.
     * @return le chemin (depart inclus), ou une liste vide si aucun sommet de la liste n'est atteignable
     */
    public List<Sommet> plusCourtCheminVersListe(Sommet depart, List<Sommet> arrivees) {
        if (!contient(depart) || arrivees == null || arrivees.isEmpty()) return List.of();

        Map<Sommet, Sommet> parent = new HashMap<>();
        Deque<Sommet> file = new ArrayDeque<>();
        parent.put(depart, null);
        file.add(depart);
        Sommet trouve = null;

        while (!file.isEmpty()) {
            Sommet courant = file.poll();
            if (arrivees.contains(courant)) {
                trouve = courant;
                break;
            }
            for (Sommet v : voisins(courant)) {
                if (!parent.containsKey(v)) {
                    parent.put(v, courant);
                    file.add(v);
                }
            }
        }

        if (trouve == null) return List.of();

        LinkedList<Sommet> chemin = new LinkedList<>();
        for (Sommet s = trouve; s != null; s = parent.get(s)) {
            chemin.addFirst(s);
        }
        return chemin;
    }

    /**
     * Distance (en nombre d'arêtes) entre depart et le plus proche sommet de la liste arrivees.
     * @return la distance, ou -1 s'il n'y a aucun chemin
     */
    public int distanceVersListe(Sommet depart, List<Sommet> arrivees) {
        List<Sommet> chemin = plusCourtCheminVersListe(depart, arrivees);
        if (chemin.isEmpty()) return -1;
        return chemin.size() - 1;
    }

    /** @return true si on peut aller de n'importe quel sommet à n'importe quel autre (aucune zone fermée). */
    public boolean estConnexe() {
        if (m_adjacence.isEmpty()) return true;

        Sommet depart = m_adjacence.keySet().iterator().next();
        Set<Sommet> visites = new HashSet<>();
        Deque<Sommet> file = new ArrayDeque<>();
        visites.add(depart);
        file.add(depart);
        while (!file.isEmpty()) {
            Sommet courant = file.poll();
            for (Sommet v : voisins(courant)) {
                if (visites.add(v)) file.add(v);   // add renvoie false si déjà visité
            }
        }
        return visites.size() == m_adjacence.size();
    }

    // --- Utilitaire : grille ---

    public static Graphe creerGrille(int taille) {
        if (taille < 2) {
            throw new IllegalArgumentException("Une grille doit faire au moins 2x2 (taille reçue : " + taille + ")");
        }
        Graphe g = new Graphe();
        for (int i = 0; i < taille * taille; i++) {
            g.ajouterSommet(new Sommet(i));
        }
        for (int l = 0; l < taille; l++) {
            for (int c = 0; c < taille; c++) {
                Sommet s = new Sommet(l * taille + c);
                if (c + 1 < taille) g.ajouterArete(s, new Sommet(l * taille + c + 1));
                if (l + 1 < taille) g.ajouterArete(s, new Sommet((l + 1) * taille + c));
            }
        }
        return g;
    }
}