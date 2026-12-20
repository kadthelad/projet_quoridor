package quoridor;

import quoridor.controller.QuoridorController;
import quoridor.view.Ecran.EcranMainMenu;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Filet de sécurité : une erreur inattendue est affichée au lieu de faire planter le jeu en silence
        Thread.setDefaultUncaughtExceptionHandler((thread, erreur) -> {
            erreur.printStackTrace();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Une erreur inattendue est survenue :\n" + erreur,
                    "Erreur", JOptionPane.ERROR_MESSAGE));
        });

        // Swing doit être manipulé depuis son propre thread
        SwingUtilities.invokeLater(() -> {
            QuoridorController qc = new QuoridorController();
            qc.setFenetre(new EcranMainMenu(qc));
        });
    }
}
