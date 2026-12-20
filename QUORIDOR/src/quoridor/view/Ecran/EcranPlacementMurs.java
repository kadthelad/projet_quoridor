package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.PartiePacman;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Écran de placement des 6 murs en mode Pac-Man (G2) :
 * - F1 niveau 1 : placement des règles (proposé au départ),
 * - F1 niveau 2 : bouton pour tirer un placement au hasard,
 * - F1 niveau 3 : placement manuel en cliquant entre deux cases (cliquer sur un mur l'enlève).
 */
public class EcranPlacementMurs extends JPanel {

    private final QuoridorController m_controller;
    private final PartiePacman m_apercu;
    private final PanneauPlateau m_vue_plateau;
    private final JLabel m_label_compteur = Theme.creerLabel(" ", Theme.POLICE_SOUS_TITRE, Theme.TEXTE);
    private final JLabel m_label_message = Theme.creerLabel(" ", Theme.POLICE_PETITE, Theme.ERREUR);
    private final JButton m_bouton_demarrer = Theme.creerBoutonPrincipal("Démarrer la partie");

    public EcranPlacementMurs(QuoridorController controller, PartiePacman apercu) {
        m_controller = controller;
        m_apercu = apercu;
        Theme.stylerEcran(this);
        setLayout(new BorderLayout(Theme.ESPACEMENT, Theme.ESPACEMENT));

        JLabel titre = Theme.creerSousTitre("Placement des murs (mode Pac-Man)");
        add(titre, BorderLayout.NORTH);

        m_vue_plateau = new PanneauPlateau() {
            @Override
            protected void dessinerContenu(Graphics2D g) {
                EcranPacman.dessinerElementsPacman(this, g, m_apercu, null);
            }
        };
        m_vue_plateau.setCouleurs(Theme.PACMAN_RAINURE, Theme.PACMAN_CASE, Theme.PACMAN_MUR,
                Theme.PACMAN_CASE_POSSIBLE, Theme.PACMAN_TRACE);
        m_vue_plateau.setPlateau(apercu.getPlateau());
        MouseAdapter souris = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { gererClic(e.getX(), e.getY()); }

            @Override
            public void mouseMoved(MouseEvent e) { gererSurvol(e.getX(), e.getY()); }

            @Override
            public void mouseExited(MouseEvent e) { m_vue_plateau.setApercuMur(null, null); }
        };
        m_vue_plateau.addMouseListener(souris);
        m_vue_plateau.addMouseMotionListener(souris);
        add(m_vue_plateau, BorderLayout.CENTER);

        add(creerColonne(), Theme.POSITION_PANNEAU_INFOS);
        mettreAJour();
    }

    private JComponent creerColonne() {
        JPanel colonne = new JPanel();
        colonne.setLayout(new BoxLayout(colonne, BoxLayout.Y_AXIS));
        colonne.setOpaque(false);
        colonne.setPreferredSize(new Dimension(Theme.LARGEUR_PANNEAU_INFOS, 100));

        JPanel carte = Theme.creerCarte();
        carte.add(m_label_compteur);
        carte.add(Box.createVerticalStrut(6));
        carte.add(Theme.creerTexteMultiligne("Le jeu se joue avec " + PartiePacman.NB_MURS_PACMAN + " murs fixes.<br>"
                + "Placement manuel : cliquez entre deux cases pour ajouter un mur, "
                + "cliquez sur un mur pour l'enlever.", Theme.LARGEUR_PANNEAU_INFOS - 40));
        carte.add(Box.createVerticalStrut(6));
        carte.add(m_label_message);
        Theme.etirerEnLargeur(carte);
        colonne.add(carte);
        colonne.add(Box.createVerticalStrut(Theme.ESPACEMENT));

        JButton boutonRegles = Theme.creerBouton("Placement des règles");
        boutonRegles.addActionListener(e -> { m_controller.placementFixe(); mettreAJour(); });
        JButton boutonHasard = Theme.creerBouton("Placement aléatoire");
        boutonHasard.addActionListener(e -> { m_controller.placementAleatoire(); mettreAJour(); });
        JButton boutonVider = Theme.creerBouton("Tout enlever (manuel)");
        boutonVider.addActionListener(e -> { m_controller.viderMursPlacement(); mettreAJour(); });
        JButton boutonRetour = Theme.creerBouton("Retour aux paramètres");
        boutonRetour.addActionListener(e -> m_controller.afficherParametres());
        m_bouton_demarrer.addActionListener(e -> demarrer());

        for (JButton bouton : new JButton[]{boutonRegles, boutonHasard, boutonVider}) {
            bouton.setAlignmentX(Component.LEFT_ALIGNMENT);
            colonne.add(bouton);
            colonne.add(Box.createVerticalStrut(8));
        }
        colonne.add(Box.createVerticalGlue());
        boutonRetour.setAlignmentX(Component.LEFT_ALIGNMENT);
        m_bouton_demarrer.setAlignmentX(Component.LEFT_ALIGNMENT);
        colonne.add(boutonRetour);
        colonne.add(Box.createVerticalStrut(8));
        colonne.add(m_bouton_demarrer);
        return colonne;
    }

    private void gererClic(int x, int y) {
        int[] existant = m_vue_plateau.murExistantSous(x, y);
        int[] mur = (existant != null) ? existant : m_vue_plateau.murSous(x, y);
        if (mur == null) return;
        String erreur = m_controller.clicMurPlacement(mur[0], mur[1], mur[2] == 1);
        mettreAJour();
        afficherMessage(erreur);
        gererSurvol(x, y);
    }

    /** Orange : ce mur sera enlevé. Vert : il peut être ajouté. Rouge : interdit. */
    private void gererSurvol(int x, int y) {
        int[] existant = m_vue_plateau.murExistantSous(x, y);
        if (existant != null) {
            m_vue_plateau.setApercuMur(existant, Theme.APERCU_MUR_RETRAIT);
            return;
        }
        int[] mur = m_vue_plateau.murSous(x, y);
        if (mur == null) {
            m_vue_plateau.setApercuMur(null, null);
            return;
        }
        boolean possible = m_apercu.raisonMurInitialImpossible(mur[0], mur[1], mur[2] == 1) == null;
        m_vue_plateau.setApercuMur(mur, possible ? Theme.APERCU_MUR_VALIDE : Theme.APERCU_MUR_INVALIDE);
    }

    private void demarrer() {
        String erreur = m_controller.demarrerPartiePacman();
        if (erreur != null) afficherMessage(erreur);
    }

    /** Affiche un message d'erreur sous le compteur (ou l'efface si message == null). */
    private void afficherMessage(String message) {
        m_label_message.setText(message == null ? " " : Theme.enHtml(message, Theme.LARGEUR_PANNEAU_INFOS - 40));
    }

    /** Met à jour le compteur de murs et le bouton "Démarrer" (actif seulement avec 6 murs). */
    public void mettreAJour() {
        int nbMurs = m_apercu.getNbMursPlaces();
        m_label_compteur.setText("Murs placés : " + nbMurs + " / " + PartiePacman.NB_MURS_PACMAN);
        m_label_compteur.setForeground(nbMurs == PartiePacman.NB_MURS_PACMAN ? Theme.TEXTE : Theme.ERREUR);
        m_bouton_demarrer.setEnabled(nbMurs == PartiePacman.NB_MURS_PACMAN);
        m_label_message.setText(" ");
        m_vue_plateau.repaint();
    }
}
