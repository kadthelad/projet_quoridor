package quoridor;

import quoridor.controller.QuoridorController;
import quoridor.view.Ecran.EcranMainMenu;

public class Main {
    public static void main(String[] args) {
        QuoridorController qc = new QuoridorController();
        qc.setFenetre(new EcranMainMenu(qc));
    }
}
