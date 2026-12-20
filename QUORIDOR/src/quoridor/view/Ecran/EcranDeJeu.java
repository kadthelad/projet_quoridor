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
import java.util.ArrayList;
import java.util.List;

/**
 * Base des écrans de jeu : le plateau au centre, une colonne d'informations sur le côté
 * (à qui le tour, une carte par joueur, aide) et l'historique des derniers coups en bas.
 * Transmet les clics au contrôleur et réagit aux notifications du modèle (patron Observateur).
 * Patron de méthode : les sous-classes ne définissent que ce qui change selon le mode
 * (dessin des pions, détails des cartes joueurs, texte d'aide).
 */
public abstract class EcranDeJeu extends JPanel implements QuoridorObserver {

    private final QuoridorController m_controller;
    protected final PanneauPlateau m_vue_plateau;
    private final JLabel m_label_tour = Theme.creerLabel(" ", Theme.POLICE_TOUR, Theme.TEXTE);
    private final JLabel m_label_etat = Theme.creerTexteDiscret(" ");
    private final JPanel m_cartes_joueurs = new JPanel();
    private final JLabel m_label_erreur = Theme.creerLabel(" ", Theme.POLICE_TEXTE_GRAS, Theme.ERREUR);
    private final List<JLabel> m_lignes_historique = new ArrayList<>();
    private final List<String> m_historique = new ArrayList<>();
    private final Timer m_minuteur_erreur;

    public EcranDeJeu(QuoridorController controller) {
        m_controller = controller;
        Theme.stylerEcran(this);
        setLayout(new BorderLayout(Theme.ESPACEMENT, Theme.ESPACEMENT));

        // Plateau : les pions sont dessinés par la sous-classe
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
        add(creerColonneInfos(), Theme.POSITION_PANNEAU_INFOS);
        add(creerHistorique(), BorderLayout.SOUTH);

        // Un message d'erreur s'efface tout seul au bout de 4 secondes
        m_minuteur_erreur = new Timer(4000, e -> m_label_erreur.setText(" "));
        m_minuteur_erreur.setRepeats(false);
    }

    protected QuoridorController getController() { return m_controller; }
    protected Partie getPartie() { return m_controller.getPartie(); }

    // =====================================================================
    // Construction des zones de l'écran
    // =====================================================================

    private JComponent creerColonneInfos() {
        ColonneInfos colonne = new ColonneInfos();

        JPanel carteTour = Theme.creerCarte();
        carteTour.add(Theme.creerTexteDiscret("À jouer"));
        carteTour.add(m_label_tour);
        carteTour.add(m_label_etat);
        Theme.etirerEnLargeur(carteTour);
        colonne.add(carteTour);
        colonne.add(Box.createVerticalStrut(Theme.ESPACEMENT));

        m_cartes_joueurs.setLayout(new BoxLayout(m_cartes_joueurs, BoxLayout.Y_AXIS));
        m_cartes_joueurs.setOpaque(false);
        m_cartes_joueurs.setAlignmentX(Component.LEFT_ALIGNMENT);
        colonne.add(m_cartes_joueurs);

        JPanel carteAide = Theme.creerCarte();
        carteAide.add(Theme.creerLabel("Comment jouer", Theme.POLICE_TEXTE_GRAS, Theme.TEXTE));
        carteAide.add(Theme.creerTexteMultiligne(texteAide(), Theme.LARGEUR_PANNEAU_INFOS - 50));
        Theme.etirerEnLargeur(carteAide);
        colonne.add(carteAide);
        colonne.add(Box.createVerticalStrut(Theme.ESPACEMENT));

        JButton boutonMenu = Theme.creerBouton("Abandonner (menu)");
        boutonMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        boutonMenu.addActionListener(e -> demanderAbandon());
        colonne.add(boutonMenu);

        // Défilement vertical si la fenêtre est trop petite pour tout afficher
        JScrollPane defilement = new JScrollPane(colonne,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        defilement.setBorder(null);
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        defilement.getVerticalScrollBar().setUnitIncrement(16);
        defilement.setPreferredSize(new Dimension(Theme.LARGEUR_PANNEAU_INFOS, 100));
        return defilement;
    }

    /**
     * Colonne verticale qui prend toujours la largeur de la zone de défilement :
     * rien ne dépasse à droite, seul le défilement vertical est possible (interface Scrollable de Swing).
     */
    private static class ColonneInfos extends JPanel implements Scrollable {
        ColonneInfos() {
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

    private JComponent creerHistorique() {
        JPanel carte = Theme.creerCarte();
        carte.add(m_label_erreur);
        for (int i = 0; i < Theme.NB_MESSAGES_HISTORIQUE; i++) {
            JLabel ligne = Theme.creerTexte(" ");
            if (i > 0) ligne.setForeground(Theme.TEXTE_DISCRET);   // les anciens messages sont plus discrets
            m_lignes_historique.add(ligne);
            carte.add(ligne);
        }
        return carte;
    }

    private void demanderAbandon() {
        int reponse = JOptionPane.showConfirmDialog(this,
                "Abandonner la partie et revenir au menu ?", "Abandonner",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (reponse == JOptionPane.YES_OPTION) {
            m_controller.retourMenu();
        }
    }

    // =====================================================================
    // Souris : case ou emplacement de mur selon la zone visée
    // =====================================================================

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

    /** Aperçu du mur sous la souris : vert s'il peut être posé, rouge sinon. */
    private void gererSurvol(int x, int y) {
        if (!modeAvecMurs() || !auTourDUnHumain()) {
            m_vue_plateau.setApercuMur(null, null);
            return;
        }
        int[] mur = m_vue_plateau.murSous(x, y);
        if (mur == null) {
            m_vue_plateau.setApercuMur(null, null);
            return;
        }
        boolean possible = getPartie().raisonMurImpossible(mur[0], mur[1], mur[2] == 1) == null;
        m_vue_plateau.setApercuMur(mur, possible ? Theme.APERCU_MUR_VALIDE : Theme.APERCU_MUR_INVALIDE);
    }

    private boolean auTourDUnHumain() {
        Partie partie = getPartie();
        return partie != null && !partie.estTerminee() && !partie.getJoueurCourant().estOrdinateur();
    }

    // =====================================================================
    // Mise à jour de l'affichage
    // =====================================================================

    /** Relit le modèle et met à jour la colonne d'informations et les cases jouables. */
    private void mettreAJour() {
        Partie partie = getPartie();
        if (partie == null) return;

        Joueur courant = partie.estTerminee() ? null : partie.getJoueurCourant();
        if (courant == null) {
            m_label_tour.setText("Partie terminée");
            m_label_tour.setForeground(Theme.TEXTE);
            m_label_tour.setIcon(null);
            m_label_etat.setText(" ");
        } else {
            m_label_tour.setText(courant.getNom());
            m_label_tour.setIcon(Theme.creerPastille(couleurJoueur(courant), 18));
            m_label_etat.setText(courant.estOrdinateur() ? "L'ordinateur réfléchit..." : "À vous de jouer !");
        }

        m_cartes_joueurs.removeAll();
        for (Joueur j : partie.getJoueurs()) {
            m_cartes_joueurs.add(creerCarteJoueur(j, j == courant));
            m_cartes_joueurs.add(Box.createVerticalStrut(Theme.ESPACEMENT / 2));
        }
        m_cartes_joueurs.revalidate();
        m_cartes_joueurs.repaint();

        // Les cases jouables ne sont montrées qu'à un humain
        if (courant != null && !courant.estOrdinateur()) {
            m_vue_plateau.setCasesPossibles(partie.destinationsPossibles(courant));
        } else {
            m_vue_plateau.setCasesPossibles(null);
        }
        m_vue_plateau.repaint();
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

    /** Ajoute une ligne en haut de l'historique (les plus anciennes disparaissent). */
    public void ajouterMessage(String message) {
        m_historique.add(0, message);
        while (m_historique.size() > Theme.NB_MESSAGES_HISTORIQUE) {
            m_historique.remove(m_historique.size() - 1);
        }
        for (int i = 0; i < m_lignes_historique.size(); i++) {
            m_lignes_historique.get(i).setText(i < m_historique.size() ? m_historique.get(i) : " ");
        }
    }

    /** Affiche un message d'erreur en rouge (coup refusé...). */
    public void afficherErreur(String message) {
        m_label_erreur.setText(message);
        m_minuteur_erreur.restart();
    }

    private void effacerErreur() {
        m_label_erreur.setText(" ");
    }

    protected Joueur joueurParId(int id) {
        for (Joueur j : getPartie().getJoueurs()) {
            if (j.getId() == id) return j;
        }
        return null;
    }

    // =====================================================================
    // Notifications du modèle
    // =====================================================================

    @Override
    public void partieCommencee(int taille, int nbJoueurs) {
        m_vue_plateau.setPlateau(getPartie().getPlateau());
        ajouterMessage("La partie commence !");
        mettreAJour();
    }

    @Override
    public void pionDeplace(int idJoueur, int depart, int destination) {
        effacerErreur();
        m_vue_plateau.setDernierDeplacement(new Sommet(depart), new Sommet(destination));
        Joueur joueur = joueurParId(idJoueur);
        if (joueur != null) ajouterMessage(joueur.getNom() + " s'est déplacé (trait sur le plateau).");
    }

    @Override
    public void murPose(int ligne, int colonne, boolean horizontal) {
        effacerErreur();
        m_vue_plateau.setDernierMur(ligne, colonne, horizontal);
        Joueur joueur = getPartie().getJoueurCourant();   // le tour n'est pas encore passé au suivant
        ajouterMessage(joueur.getNom() + " a posé un mur " + (horizontal ? "horizontal" : "vertical") + " (en orange).");
    }

    @Override
    public void joueurActifChange(int idJoueur) {
        mettreAJour();
    }

    @Override
    public void evenement(String description) {
        ajouterMessage(description);
    }

    @Override
    public void partieTerminee(String vainqueur) {
        ajouterMessage("Partie terminée : " + vainqueur + " gagne !");
        mettreAJour();
    }

    // =====================================================================
    // Ce qui change selon le mode de jeu
    // =====================================================================

    /** Dessine les pions : pions classiques, ou Pac-Man, fantômes et pac-gommes. */
    protected abstract void dessinerPions(Graphics2D g);

    /** Couleur utilisée pour ce joueur (pion, pastille des cartes). */
    protected abstract Color couleurJoueur(Joueur joueur);

    /** Ajoute les lignes propres au mode dans la carte d'un joueur (murs, vies...). */
    protected abstract void completerCarte(JPanel carte, Joueur joueur);

    /** Texte d'aide affiché dans la colonne d'informations (HTML simple autorisé). */
    protected abstract String texteAide();

    /** @return true si les joueurs peuvent poser des murs pendant la partie. */
    protected abstract boolean modeAvecMurs();
}
