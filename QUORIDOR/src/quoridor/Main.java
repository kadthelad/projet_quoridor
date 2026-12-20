package quoridor;

import quoridor.controller.QuoridorController;
import quoridor.view.Ecran.EcranMainMenu;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Une erreur inattendue est affichée au lieu de passer inaperçue
        Thread.setDefaultUncaughtExceptionHandler((thread, erreur) -> {
            erreur.printStackTrace();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Une erreur inattendue est survenue :\n" + erreur,
                    "Erreur", JOptionPane.ERROR_MESSAGE));
        });

        // MVC : le contrôleur est relié à la fenêtre ; Swing se manipule depuis son propre thread
        SwingUtilities.invokeLater(() -> {
            QuoridorController qc = new QuoridorController();
            qc.setFenetre(new EcranMainMenu(qc));
        });
    }
}
