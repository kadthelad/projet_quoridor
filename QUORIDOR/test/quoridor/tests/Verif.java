package quoridor.tests;

import quoridor.model.observer.QuoridorObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Mini outil de test fait maison (pas besoin de JUnit) :
 * chaque vérification réussie est comptée, chaque échec est affiché.
 */
public final class Verif {

    private static int s_reussies = 0;
    private static final List<String> s_echecs = new ArrayList<>();

    private Verif() { }

    public static void titre(String nom) {
        System.out.println("- " + nom);
    }

    public static void verifier(boolean condition, String description) {
        if (condition) {
            s_reussies++;
        } else {
            s_echecs.add(description);
            System.out.println("    ÉCHEC : " + description);
        }
    }

    public static void verifierEgal(Object attendu, Object obtenu, String description) {
        verifier(Objects.equals(attendu, obtenu), description + " (attendu : " + attendu + ", obtenu : " + obtenu + ")");
    }

    /** Vérifie que le code lève bien une erreur (IllegalArgumentException ou IllegalStateException). */
    public static void verifierErreur(Runnable code, String description) {
        try {
            code.run();
            verifier(false, description + " (aucune erreur levée)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            verifier(true, description);
        }
    }

    public static int getNbReussies() { return s_reussies; }
    public static int getNbEchecs() { return s_echecs.size(); }

    /** Observateur qui retient juste ce qu'il faut pour les tests. */
    public static class Espion implements QuoridorObserver {
        public String vainqueur = null;
        public int nbEvenements = 0;
        public int nbDeplacements = 0;
        public int nbMurs = 0;

        @Override public void partieCommencee(int taille, int nbJoueurs) { }
        @Override public void pionDeplace(int idJoueur, int depart, int destination) { nbDeplacements++; }
        @Override public void murPose(int ligne, int colonne, boolean horizontal) { nbMurs++; }
        @Override public void joueurActifChange(int idJoueur) { }
        @Override public void evenement(String description) { nbEvenements++; }
        @Override public void partieTerminee(String vainqueur) { this.vainqueur = vainqueur; }
    }
}
