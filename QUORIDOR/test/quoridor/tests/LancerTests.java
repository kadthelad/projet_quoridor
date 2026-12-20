package quoridor.tests;

/** Lance tous les tests du modèle et affiche le bilan (commandes dans INSTALL.md). */
public class LancerTests {

    public static void main(String[] args) {
        System.out.println("=== Tests du Quoridor ===");
        TestGraphe.lancer();
        TestPlateau.lancer();
        TestPartieQuoridor.lancer();
        TestOrdinateur.lancer();
        TestPartiePacman.lancer();

        System.out.println();
        System.out.println(Verif.getNbReussies() + " vérifications réussies, " + Verif.getNbEchecs() + " échec(s).");
        if (Verif.getNbEchecs() > 0) {
            System.exit(1);
        }
    }
}
