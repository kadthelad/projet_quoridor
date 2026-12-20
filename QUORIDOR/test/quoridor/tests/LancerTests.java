package quoridor.tests;

/**
 * Lance tous les petits tests du modèle et affiche le bilan.
 * En ligne de commande (depuis QUORIDOR/) :
 *   find src test -name "*.java" > sources.txt
 *   javac -d out @sources.txt
 *   java -cp out quoridor.tests.LancerTests
 */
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
            System.exit(1);   // code d'erreur : utile si on lance les tests depuis un script
        }
    }
}
