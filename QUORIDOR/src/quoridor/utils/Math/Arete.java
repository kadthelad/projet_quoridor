package quoridor.utils.Math;

public class Arete {

    private final Sommet a;
    private final Sommet b;

    public Arete(Sommet a, Sommet b) {
        this.a = a;
        this.b = b;
    }

    public Sommet getA() { return a; }
    public Sommet getB() { return b; }

    /** Renvoie l'extrémité opposée à s. */
    public Sommet autre(Sommet s) {
        if (s.equals(a)) return b;
        if (s.equals(b)) return a;
        throw new IllegalArgumentException(s + " n'est pas une extrémité de " + this);
    }

    /** Deux arêtes sont égales si elles relient les mêmes sommets, peu importe le sens. */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Arete e)) return false;
        return (a.equals(e.a) && b.equals(e.b)) || (a.equals(e.b) && b.equals(e.a));
    }

    /** Doit rester cohérent avec equals : la somme ne dépend pas du sens de l'arête. */
    @Override
    public int hashCode() {
        return a.hashCode() + b.hashCode();
    }

    @Override
    public String toString() {
        return "Arete(" + a.getId() + " - " + b.getId() + ")";
    }
}