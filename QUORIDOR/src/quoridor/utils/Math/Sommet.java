package quoridor.utils.Math;

import java.util.Objects;

/** Sommet du graphe : une case du plateau, identifiée par son numéro. */
public class Sommet {

    private final int id;

    public Sommet(int id) {
        this.id = id;
    }

    public int getId() { return id; }

    /** Deux sommets sont égaux s'ils représentent la même case (nécessaire pour les Map et contains). */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sommet s)) return false;
        return id == s.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Sommet(" + id + ")";
    }
}
