package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Parametres;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Écran de configuration (G1) : mode de jeu, taille de la grille, nombre de joueurs et de murs,
 * ordinateur et son niveau (mode classique), qui joue Pac-Man et les fantômes (mode Pac-Man).
 * Le bouton "Suivant" crée un Parametres et appelle controller.lancerPartie(...).
 */
public class EcranSettings extends JPanel {

    private static final int[] TAILLES = {9, 11};
    private static final int[] NB_JOUEURS = {2, 4};
    private static final int[] NB_MURS = {8, 10, 12};
    /** Même ordre que Parametres.NiveauOrdinateur.values() : FACILE, MOYEN, IMITATION, DIFFICILE. */
    private static final String[] LIBELLES_NIVEAUX = {
            "Facile (joue au hasard)",
            "Moyen (va vers l'avant)",
            "Imitation (copie vos choix)",
            "Difficile (plus court chemin)",
    };
    private static final int LARGEUR_LIBELLE = 230;

    private final QuoridorController m_controller;

    private final JRadioButton m_mode_classique = new JRadioButton("Classique");
    private final JRadioButton m_mode_pacman = new JRadioButton("Pac-Man");
    private final JComboBox<String> m_taille = new JComboBox<>(new String[]{"9 x 9 (officiel)", "11 x 11"});
    private final JComboBox<String> m_nb_joueurs = new JComboBox<>(new String[]{"2 joueurs", "4 joueurs"});
    private final JComboBox<String> m_nb_murs = new JComboBox<>(new String[]{"8", "10 (officiel)", "12"});
    private final JCheckBox m_contre_ordinateur = new JCheckBox("Le joueur 2 est l'ordinateur");
    private final JComboBox<String> m_niveau = new JComboBox<>(LIBELLES_NIVEAUX);
    private final JCheckBox m_pacman_ordinateur = new JCheckBox("Pac-Man est joué par l'ordinateur");
    private final JCheckBox m_fantomes_ordinateur = new JCheckBox("Les fantômes sont joués par l'ordinateur");

    /** @param initiaux paramètres affichés au départ (ceux de la dernière partie), ou null pour les valeurs par défaut */
    public EcranSettings(QuoridorController controller, Parametres initiaux) {
        m_controller = controller;
        Theme.stylerEcran(this);
        setLayout(new BorderLayout(Theme.ESPACEMENT, Theme.ESPACEMENT));

        JPanel contenu = new JPanel();
        contenu.setOpaque(false);
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));

        JLabel titre = Theme.creerSousTitre("Paramètres de la partie");
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenu.add(titre);
        contenu.add(Box.createVerticalStrut(Theme.ESPACEMENT));

        ButtonGroup groupeMode = new ButtonGroup();
        groupeMode.add(m_mode_classique);
        groupeMode.add(m_mode_pacman);

        JPanel cartePartie = creerCarteSection("Partie");
        cartePartie.add(creerLigne("Mode de jeu", m_mode_classique, m_mode_pacman));
        cartePartie.add(creerLigne("Taille de la grille", m_taille));
        contenu.add(cartePartie);
        contenu.add(Box.createVerticalStrut(Theme.ESPACEMENT));

        JPanel carteClassique = creerCarteSection("Mode classique");
        carteClassique.add(creerLigne("Nombre de joueurs", m_nb_joueurs));
        carteClassique.add(creerLigne("Murs par joueur", m_nb_murs));
        carteClassique.add(creerLigne("Contre l'ordinateur (2 joueurs)", m_contre_ordinateur));
        carteClassique.add(creerLigne("Niveau de l'ordinateur", m_niveau));
        contenu.add(carteClassique);
        contenu.add(Box.createVerticalStrut(Theme.ESPACEMENT));

        JPanel cartePacman = creerCarteSection("Mode Pac-Man");
        cartePacman.add(creerLigne("Pac-Man", m_pacman_ordinateur));
        cartePacman.add(creerLigne("Fantômes", m_fantomes_ordinateur));
        cartePacman.add(creerLigne("", Theme.creerTexteDiscret("Les murs se placent à l'écran suivant.")));
        contenu.add(cartePacman);

        JScrollPane defilement = new JScrollPane(contenu);
        defilement.setBorder(null);
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        add(defilement, BorderLayout.CENTER);
        add(creerBarreBoutons(), BorderLayout.SOUTH);

        for (JComponent champ : new JComponent[]{m_mode_classique, m_mode_pacman, m_taille, m_nb_joueurs,
                m_nb_murs, m_contre_ordinateur, m_niveau, m_pacman_ordinateur, m_fantomes_ordinateur}) {
            Theme.stylerChamp(champ);
        }

        remplir(initiaux == null ? new Parametres() : initiaux);

        m_mode_classique.addActionListener(e -> mettreAJourChamps());
        m_mode_pacman.addActionListener(e -> mettreAJourChamps());
        m_nb_joueurs.addActionListener(e -> mettreAJourChamps());
        m_contre_ordinateur.addActionListener(e -> mettreAJourChamps());
        mettreAJourChamps();
    }

    // =====================================================================
    // Construction
    // =====================================================================

    private JPanel creerCarteSection(String titre) {
        JPanel carte = Theme.creerCarte();
        carte.add(Theme.creerLabel(titre, Theme.POLICE_TEXTE_GRAS, Theme.ACCENT));
        carte.add(Box.createVerticalStrut(4));
        return carte;
    }

    private JPanel creerLigne(String libelle, JComponent... champs) {
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligne.setOpaque(false);
        ligne.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label = Theme.creerTexte(libelle);
        label.setPreferredSize(new Dimension(LARGEUR_LIBELLE, label.getPreferredSize().height));
        ligne.add(label);
        for (JComponent champ : champs) ligne.add(champ);
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, ligne.getPreferredSize().height));
        return ligne;
    }

    private JPanel creerBarreBoutons() {
        JPanel barre = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.ESPACEMENT, 0));
        barre.setOpaque(false);
        JButton boutonRetour = Theme.creerBouton("Retour");
        boutonRetour.addActionListener(e -> m_controller.retourMenu());
        JButton boutonSuivant = Theme.creerBoutonPrincipal("Suivant");
        boutonSuivant.addActionListener(e -> valider());
        barre.add(boutonRetour);
        barre.add(boutonSuivant);
        return barre;
    }

    // =====================================================================
    // Lecture / écriture des champs
    // =====================================================================

    /** Sélectionne dans les champs les valeurs de parametres. */
    private void remplir(Parametres parametres) {
        m_mode_classique.setSelected(!parametres.estModePacMan());
        m_mode_pacman.setSelected(parametres.estModePacMan());
        m_taille.setSelectedIndex(indiceDe(TAILLES, parametres.getTaillePlateau()));
        m_nb_joueurs.setSelectedIndex(indiceDe(NB_JOUEURS, parametres.getNbJoueurs()));
        m_nb_murs.setSelectedIndex(indiceDe(NB_MURS, parametres.getNbMurs()));
        m_contre_ordinateur.setSelected(parametres.getNbJoueursOrdinateur() > 0);
        m_niveau.setSelectedIndex(parametres.getNiveauOrdinateur().ordinal());
        m_pacman_ordinateur.setSelected(parametres.isPacmanOrdinateur());
        m_fantomes_ordinateur.setSelected(parametres.isFantomesOrdinateur());
    }

    private static int indiceDe(int[] valeurs, int valeur) {
        for (int i = 0; i < valeurs.length; i++) {
            if (valeurs[i] == valeur) return i;
        }
        return 0;
    }

    /** Grise les champs qui n'ont pas de sens avec les choix actuels (G1). */
    private void mettreAJourChamps() {
        boolean classique = m_mode_classique.isSelected();
        boolean deuxJoueurs = NB_JOUEURS[m_nb_joueurs.getSelectedIndex()] == 2;

        m_nb_joueurs.setEnabled(classique);
        m_nb_murs.setEnabled(classique);
        m_contre_ordinateur.setEnabled(classique && deuxJoueurs);
        if (!m_contre_ordinateur.isEnabled()) m_contre_ordinateur.setSelected(false);
        m_niveau.setEnabled(classique && m_contre_ordinateur.isSelected());

        m_pacman_ordinateur.setEnabled(!classique);
        m_fantomes_ordinateur.setEnabled(!classique);
    }

    private void valider() {
        try {
            boolean classique = m_mode_classique.isSelected();
            Parametres.ModeDeJeu mode = classique ? Parametres.ModeDeJeu.CLASSIQUE : Parametres.ModeDeJeu.PAC_MAN;
            int taille = TAILLES[m_taille.getSelectedIndex()];
            // En mode Pac-Man, le nombre de joueurs et de murs du mode classique ne sert pas (valeurs par défaut)
            int nbJoueurs = classique ? NB_JOUEURS[m_nb_joueurs.getSelectedIndex()] : 2;
            int nbMurs = NB_MURS[m_nb_murs.getSelectedIndex()];
            int nbOrdinateurs = (classique && m_contre_ordinateur.isSelected()) ? 1 : 0;
            Parametres.NiveauOrdinateur niveau = Parametres.NiveauOrdinateur.values()[m_niveau.getSelectedIndex()];

            Parametres parametres = new Parametres(mode, taille, nbJoueurs, nbMurs, nbOrdinateurs, niveau,
                    m_pacman_ordinateur.isSelected(), m_fantomes_ordinateur.isSelected());
            m_controller.lancerPartie(parametres);
        } catch (IllegalArgumentException ex) {
            // Ne devrait pas arriver grâce aux champs grisés, mais on prévient proprement l'utilisateur
            JOptionPane.showMessageDialog(this, "Paramètres invalides : " + ex.getMessage(),
                    "Paramètres", JOptionPane.ERROR_MESSAGE);
        }
    }
}
