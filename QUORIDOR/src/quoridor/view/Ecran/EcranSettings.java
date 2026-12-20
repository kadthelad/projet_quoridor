package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Parametres;

import javax.swing.*;
import java.awt.*;

/**
 * Écran de configuration : taille de la grille, nombre de murs, mode de jeu,
 * nombre de joueurs, contre l'ordinateur ou non.
 * Le bouton de validation crée un Parametres et appelle controller.lancerPartie(...).
 */
public class EcranSettings extends JPanel {

    private final QuoridorController m_controller;

    private final JRadioButton m_modeClassique = new JRadioButton("Classique", true);
    private final JRadioButton m_modePacman = new JRadioButton("Pac-Man");
    private final JComboBox<Integer> m_taille = new JComboBox<>(new Integer[]{9, 11});
    private final JComboBox<Integer> m_nbJoueurs = new JComboBox<>(new Integer[]{2, 4});
    private final JComboBox<Integer> m_nbMurs = new JComboBox<>(new Integer[]{8, 10, 12});
    private final JCheckBox m_contreOrdinateur = new JCheckBox("Contre l'ordinateur");

    public EcranSettings(QuoridorController controller) {
        m_controller = controller;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        JLabel titre = new JLabel("Paramètres de la partie");
        titre.setFont(titre.getFont().deriveFont(28f));
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titre);
        add(Box.createVerticalStrut(30));

        ButtonGroup groupeMode = new ButtonGroup();
        groupeMode.add(m_modeClassique);
        groupeMode.add(m_modePacman);
        add(creerLigne("Mode de jeu :", m_modeClassique, m_modePacman));

        add(creerLigne("Taille de la grille :", m_taille));
        add(creerLigne("Nombre de joueurs :", m_nbJoueurs));
        add(creerLigne("Nombre de murs par joueur :", m_nbMurs));
        add(creerLigne("", m_contreOrdinateur));

        add(Box.createVerticalStrut(30));
        JButton btnJouer = new JButton("Jouer");
        btnJouer.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnJouer.setFont(btnJouer.getFont().deriveFont(18f));
        btnJouer.addActionListener(e -> lancerPartie());
        add(btnJouer);

        m_modeClassique.addActionListener(e -> mettreAJourEtatsChamps());
        m_modePacman.addActionListener(e -> mettreAJourEtatsChamps());
        m_nbJoueurs.addActionListener(e -> mettreAJourEtatsChamps());
        mettreAJourEtatsChamps();
    }

    private JPanel creerLigne(String libelle, JComponent... composants) {
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ligne.setAlignmentX(Component.CENTER_ALIGNMENT);
        if (!libelle.isEmpty()) ligne.add(new JLabel(libelle));
        for (JComponent c : composants) ligne.add(c);
        return ligne;
    }

    /** Un joueur contre l'ordinateur n'a de sens qu'en mode classique à 2 joueurs (G1). */
    private void mettreAJourEtatsChamps() {
        boolean classique = m_modeClassique.isSelected();
        m_nbJoueurs.setEnabled(classique);
        boolean deuxJoueurs = !classique || (int) m_nbJoueurs.getSelectedItem() == 2;
        m_contreOrdinateur.setEnabled(classique && deuxJoueurs);
        if (!m_contreOrdinateur.isEnabled()) m_contreOrdinateur.setSelected(false);
    }

    private void lancerPartie() {
        Parametres.ModeDeJeu mode = m_modeClassique.isSelected()
                ? Parametres.ModeDeJeu.CLASSIQUE
                : Parametres.ModeDeJeu.PAC_MAN;
        int taille = (int) m_taille.getSelectedItem();
        // En mode Pacman, le nombre de "joueurs" du modèle générique n'est pas utilisé
        // (Pacman + les fantômes sont créés directement par PartiePacman) ; valeur ignorée.
        int nbJoueurs = mode == Parametres.ModeDeJeu.CLASSIQUE ? (int) m_nbJoueurs.getSelectedItem() : 2;
        int nbMurs = (int) m_nbMurs.getSelectedItem();
        int nbOrdinateurs = m_contreOrdinateur.isSelected() ? 1 : 0;

        Parametres parametres = new Parametres(mode, taille, nbJoueurs, nbMurs, nbOrdinateurs);
        m_controller.lancerPartie(parametres);
    }
}
