package quoridor.model.jeu;

/**
 * Niveau "Imitation" (E1 niveau 2) : l'ordinateur reproduit le choix du joueur humain.
 * - Si l'humain vient de poser un mur, l'ordinateur pose aussi un mur (le plus gênant possible,
 *   sinon un mur au hasard).
 * - Si l'humain vient de se déplacer, l'ordinateur se déplace (sur le plus court chemin).
 */
public class StrategieImitation extends StrategiePlusCourtChemin {

    @Override
    public void jouer(Partie partie, Joueur joueur) {
        if (partie.dernierCoupEtaitUnMur() && joueur.peutPoserMur()) {
            Joueur adversaire = adversaireLePlusAvance(partie, joueur);
            if (adversaire != null && poserMeilleurMur(partie, joueur, adversaire, 1)) return;
            if (poserMurAleatoire(partie)) return;
        }
        deplacerPlusCourtChemin(partie, joueur);
    }
}
