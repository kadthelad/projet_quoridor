package quoridor.view.Ecran;

import quoridor.controller.QuoridorController;
import quoridor.model.jeu.Joueur;
import quoridor.model.jeu.Partie;
import quoridor.model.observer.QuoridorObserver;
import quoridor.utils.Math.Sommet;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Base des écrans de jeu : plateau au centre, profils des joueurs sur le côté.
 * MVC : les clics partent vers le contrôleur, et l'écran se met à jour quand le modèle le notifie.
 * Les sous-classes ne définissent que ce qui dépend du mode (pions, contenu des profils).
 */
public abstract class EcranDeJeu extends JPanel implements QuoridorObserver {

    private final QuoridorController m_controller;
    protected final PanneauPlateau m_vue_plateau;
    private final JPanel m_cartes_joueurs = new JPanel();

    public EcranDeJeu(QuoridorController controller) {
        m_controller = controller;
        Theme.stylerEcran(this);
        setLayout(new BorderLayout(Theme.ESPACEMENT, Theme.ESPACEMENT));

        m_vue_plateau = new PanneauPlateau() {
            @Override
            protected void dessinerContenu(Graphics2D g) {
                dessinerPions(g);
            }
        };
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
        add(creerColonneJoueurs(), Theme.POSITION_PANNEAU_INFOS);
    }

    protected Partie getPartie() { return m_controller.getPartie(); }

    private JComponent creerColonneJoueurs() {
        ColonneJoueurs colonne = new ColonneJoueurs();

        m_cartes_joueurs.setLayout(new BoxLayout(m_cartes_joueurs, BoxLayout.Y_AXIS));
        m_cartes_joueurs.setOpaque(false);
        m_cartes_joueurs.setAlignmentX(Component.LEFT_ALIGNMENT);
        colonne.add(m_cartes_joueurs);
        colonne.add(Box.createVerticalStrut(Theme.ESPACEMENT));

        JButton boutonMenu = Theme.creerBouton("Abandonner (menu)");
        boutonMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        boutonMenu.addActionListener(e -> demanderAbandon());
        colonne.add(boutonMenu);

        JScrollPane defilement = new JScrollPane(colonne,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        defilement.setBorder(null);
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        defilement.getVerticalScrollBar().setUnitIncrement(16);
        defilement.setPreferredSize(new Dimension(Theme.LARGEUR_PANNEAU_INFOS, 100));
        return defilement;
    }

    /** Colonne qui prend toujours la largeur de la zone de défilement : seul le défilement vertical existe. */
    private static class ColonneJoueurs extends JPanel implements Scrollable {
        ColonneJoueurs() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override
        public int getScrollableUnitIncrement(Rectangle zone, int orientation, int direction) { return 16; }

        @Override
        public int getScrollableBlockIncrement(Rectangle zone, int orientation, int direction) { return zone.height; }

        @Override
        public boolean getScrollableTracksViewportWidth() { return true; }

        @Override
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private void demanderAbandon() {
        int reponse = JOptionPane.showConfirmDialog(this,
                "Abandonner la partie et revenir au menu ?", "Abandonner",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (reponse == JOptionPane.YES_OPTION) {
            m_controller.retourMenu();
        }
    }

    /** MVC : la vue repère la case ou le mur cliqué, le contrôleur décide quoi faire. */
    private void gererClic(int x, int y) {
        int[] caseVisee = m_vue_plateau.caseSous(x, y);
        if (caseVisee != null) {
            m_controller.clicCase(caseVisee[0], caseVisee[1]);
            return;
        }
        if (!modeAvecMurs()) return;
        int[] mur = m_vue_plateau.murSous(x, y);
        if (mur != null) {
            m_controller.clicMur(mur[0], mur[1], mur[2] == 1);
        }
    }

    /** Aperçu du mur survolé : vert s'il peut être posé, rouge sinon (la raison s'affiche en info-bulle). */
    private void gererSurvol(int x, int y) {
        int[] mur = (modeAvecMurs() && auTourDUnHumain()) ? m_vue_plateau.murSous(x, y) : null;
        if (mur == null) {
            m_vue_plateau.setApercuMur(null, null);
            m_vue_plateau.setToolTipText(null);
            return;
        }
        String raison = getPartie().raisonMurImpossible(mur[0], mur[1], mur[2] == 1);
        m_vue_plateau.setApercuMur(mur, raison == null ? Theme.APERCU_MUR_VALIDE : Theme.APERCU_MUR_INVALIDE);
        m_vue_plateau.setToolTipText(raison);
    }

    private boolean auTourDUnHumain() {
        Partie partie = getPartie();
        return partie != null && !partie.estTerminee() && !partie.getJoueurCourant().estOrdinateur();
    }

    /** Relit le modèle : profils des joueurs (celui qui joue est entouré) et cases jouables. */
    private void mettreAJour() {
        Partie partie = getPartie();
        if (partie == null) return;
        Joueur courant = partie.estTerminee() ? null : partie.getJoueurCourant();

        m_cartes_joueurs.removeAll();
        for (Joueur j : partie.getJoueurs()) {
            m_cartes_joueurs.add(creerCarteJoueur(j, j == courant));
            m_cartes_joueurs.add(Box.createVerticalStrut(Theme.ESPACEMENT / 2));
        }
        m_cartes_joueurs.revalidate();
        m_cartes_joueurs.repaint();

        if (courant != null && !courant.estOrdinateur()) {
            m_vue_plateau.setCasesPossibles(partie.destinationsPossibles(courant));
        } else {
            m_vue_plateau.setCasesPossibles(null);
        }
    }

    private JPanel creerCarteJoueur(Joueur joueur, boolean actif) {
        JPanel carte = Theme.creerCarte();
        if (actif) carte.setBorder(Theme.bordureCarte(Theme.ACCENT, 3));

        String nom = joueur.getNom();
        if (joueur.estOrdinateur() && !nom.contains("Ordinateur")) nom += "  (ordinateur)";
        JLabel titre = Theme.creerLabel(nom, Theme.POLICE_TEXTE_GRAS, Theme.TEXTE);
        titre.setIcon(Theme.creerPastille(couleurJoueur(joueur), 14));
        titre.setIconTextGap(8);
        carte.add(titre);
        completerCarte(carte, joueur);
        Theme.etirerEnLargeur(carte);
        return carte;
    }

    // ===== Notifications du modèle =====

    @Override
    public void partieCommencee(int taille, int nbJoueurs) {
        m_vue_plateau.setPlateau(getPartie().getPlateau());
        mettreAJour();
    }

    @Override
    public void pionDeplace(int idJoueur, int depart, int destination) {
        m_vue_plateau.setAnciennePosition(new Sommet(depart));
    }

    @Override
    public void murPose(int ligne, int colonne, boolean horizontal) {
        m_vue_plateau.setDernierMur(ligne, colonne, horizontal);
    }

    @Override
    public void joueurActifChange(int idJoueur) {
        mettreAJour();
    }

    @Override
    public void partieTerminee(String vainqueur) {
        mettreAJour();
    }

    // ===== Ce qui change selon le mode =====

    protected abstract void dessinerPions(Graphics2D g);

    /** Couleur de la pastille du profil. */
    protected abstract Color couleurJoueur(Joueur joueur);

    /** Lignes propres au mode dans le profil d'un joueur (murs, vies...). */
    protected abstract void completerCarte(JPanel carte, Joueur joueur);

    protected abstract boolean modeAvecMurs();
}
