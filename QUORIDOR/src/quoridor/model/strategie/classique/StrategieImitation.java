package quoridor.model.strategie.classique;

import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;

/** Niveau Imitation (E1 niveau 2) : pose un mur si l'humain vient d'en poser un, sinon se déplace. */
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
