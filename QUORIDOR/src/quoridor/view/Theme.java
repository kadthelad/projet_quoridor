package quoridor.view;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * TOUTE l'apparence de l'application est réglée ici : couleurs, polices, tailles et disposition.
 * Pour changer le style du jeu, il suffit de modifier les constantes de cette classe :
 * aucun écran ne contient de couleur ou de police "en dur".
 *
 * Les méthodes creerXxx() fabriquent des composants Swing déjà stylés,
 * pour que tous les écrans se ressemblent.
 */
public final class Theme {

    private Theme() { }   // classe utilitaire : on ne crée pas d'objet Theme

    // =====================================================================
    // Fenêtre
    // =====================================================================
    public static final String TITRE_FENETRE = "Quoridor";
    public static final int LARGEUR_FENETRE = 1050;
    public static final int HAUTEUR_FENETRE = 780;
    public static final int LARGEUR_MIN_FENETRE = 820;
    public static final int HAUTEUR_MIN_FENETRE = 620;

    // =====================================================================
    // Disposition
    // =====================================================================
    /** Côté où se trouve la colonne d'informations pendant la partie : BorderLayout.EAST ou BorderLayout.WEST. */
    public static final String POSITION_PANNEAU_INFOS = BorderLayout.EAST;
    public static final int LARGEUR_PANNEAU_INFOS = 280;
    public static final int MARGE_ECRAN = 18;          // marge autour de chaque écran
    public static final int ESPACEMENT = 12;           // espace entre deux éléments
    public static final int MARGE_PLATEAU = 14;        // marge autour du plateau dessiné
    public static final double RATIO_EPAISSEUR_MUR = 0.22;   // épaisseur d'un mur / taille d'une case
    public static final int LARGEUR_BOUTON = 260;
    public static final int HAUTEUR_BOUTON = 42;
    public static final int NB_MESSAGES_HISTORIQUE = 3;      // lignes de l'historique sous le plateau

    // =====================================================================
    // Couleurs générales
    // =====================================================================
    public static final Color FOND = new Color(244, 241, 234);            // fond des écrans
    public static final Color FOND_CARTE = Color.WHITE;                   // fond des encadrés
    public static final Color BORDURE_CARTE = new Color(221, 213, 199);
    public static final Color TEXTE = new Color(38, 38, 38);
    public static final Color TEXTE_DISCRET = new Color(112, 108, 100);
    public static final Color ACCENT = new Color(47, 111, 176);           // bouton principal, joueur actif
    public static final Color ACCENT_SURVOL = new Color(33, 89, 148);
    public static final Color TEXTE_SUR_ACCENT = Color.WHITE;
    public static final Color BOUTON = Color.WHITE;
    public static final Color BOUTON_SURVOL = new Color(236, 231, 221);
    public static final Color BOUTON_DESACTIVE = new Color(214, 210, 203);
    public static final Color ERREUR = new Color(186, 48, 38);
    public static final Color EVENEMENT = new Color(160, 90, 10);         // messages importants (Pac-Man attrapé...)

    // =====================================================================
    // Plateau du mode classique
    // =====================================================================
    public static final Color PLATEAU_RAINURE = new Color(183, 152, 108); // espaces entre les cases
    public static final Color PLATEAU_CASE = new Color(238, 222, 190);
    public static final Color PLATEAU_MUR = new Color(78, 46, 22);
    public static final Color MUR_DERNIER = new Color(230, 126, 34);      // le dernier mur posé ressort
    public static final Color APERCU_MUR_VALIDE = new Color(46, 160, 67, 170);
    public static final Color APERCU_MUR_INVALIDE = new Color(200, 45, 40, 130);
    public static final Color APERCU_MUR_RETRAIT = new Color(230, 126, 34, 170);
    public static final Color CASE_POSSIBLE = new Color(46, 150, 70, 150);  // pastille des cases jouables
    public static final Color TRACE_DEPLACEMENT = new Color(30, 30, 30, 90); // flèche du dernier déplacement
    public static final Color HALO_JOUEUR_ACTIF = new Color(255, 196, 0);
    public static final Color CONTOUR_PION = new Color(30, 30, 30, 160);
    public static final Color TEXTE_PION = Color.WHITE;

    /** Couleur de chaque joueur du mode classique (joueur 1, 2, 3, 4). */
    public static final Color[] COULEURS_JOUEURS = {
            new Color(47, 111, 176),   // bleu
            new Color(196, 60, 52),    // rouge
            new Color(52, 150, 82),    // vert
            new Color(140, 80, 170),   // violet
    };

    // =====================================================================
    // Plateau du mode Pac-Man (ambiance "borne d'arcade")
    // =====================================================================
    public static final Color PACMAN_RAINURE = new Color(10, 10, 28);
    public static final Color PACMAN_CASE = new Color(30, 30, 66);
    public static final Color PACMAN_MUR = new Color(60, 110, 240);
    public static final Color PACMAN = new Color(255, 214, 10);
    public static final Color PAC_GOMME = new Color(255, 236, 205);
    public static final Color PACMAN_CASE_POSSIBLE = new Color(120, 230, 140, 170);
    public static final Color PACMAN_TRACE = new Color(255, 255, 255, 90);
    public static final Color YEUX_FANTOME = Color.WHITE;
    public static final Color PUPILLES_FANTOME = new Color(30, 60, 160);

    /** Couleur de chaque fantôme : Blinky, Pinky, Inky, Clyde. */
    public static final Color[] COULEURS_FANTOMES = {
            new Color(232, 66, 58),    // rouge
            new Color(245, 154, 200),  // rose
            new Color(63, 199, 232),   // cyan
            new Color(245, 162, 58),   // orange
    };

    // =====================================================================
    // Polices ("SansSerif" existe sur tous les systèmes)
    // =====================================================================
    public static final String NOM_POLICE = "SansSerif";
    public static final Font POLICE_TITRE = new Font(NOM_POLICE, Font.BOLD, 44);
    public static final Font POLICE_SOUS_TITRE = new Font(NOM_POLICE, Font.BOLD, 20);
    public static final Font POLICE_TEXTE = new Font(NOM_POLICE, Font.PLAIN, 15);
    public static final Font POLICE_TEXTE_GRAS = new Font(NOM_POLICE, Font.BOLD, 15);
    public static final Font POLICE_PETITE = new Font(NOM_POLICE, Font.PLAIN, 13);
    public static final Font POLICE_BOUTON = new Font(NOM_POLICE, Font.BOLD, 15);
    public static final Font POLICE_TOUR = new Font(NOM_POLICE, Font.BOLD, 22);

    // =====================================================================
    // Fabriques de composants (même style partout)
    // =====================================================================

    /** Fond et marges d'un écran complet. */
    public static void stylerEcran(JComponent ecran) {
        ecran.setBackground(FOND);
        ecran.setOpaque(true);
        ecran.setBorder(BorderFactory.createEmptyBorder(MARGE_ECRAN, MARGE_ECRAN, MARGE_ECRAN, MARGE_ECRAN));
    }

    public static JLabel creerTitre(String texte) {
        return creerLabel(texte, POLICE_TITRE, TEXTE);
    }

    public static JLabel creerSousTitre(String texte) {
        return creerLabel(texte, POLICE_SOUS_TITRE, TEXTE);
    }

    public static JLabel creerTexte(String texte) {
        return creerLabel(texte, POLICE_TEXTE, TEXTE);
    }

    public static JLabel creerTexteDiscret(String texte) {
        return creerLabel(texte, POLICE_PETITE, TEXTE_DISCRET);
    }

    public static JLabel creerLabel(String texte, Font police, Color couleur) {
        JLabel label = new JLabel(texte);
        label.setFont(police);
        label.setForeground(couleur);
        return label;
    }

    /**
     * Texte sur plusieurs lignes, coupé automatiquement à la largeur donnée (en pixels).
     * Le texte peut contenir des balises HTML simples (&lt;br&gt;, &lt;b&gt;...).
     */
    public static JLabel creerTexteMultiligne(String texte, int largeur) {
        return creerLabel(enHtml(texte, largeur), POLICE_PETITE, TEXTE_DISCRET);
    }

    /**
     * Entoure le texte de HTML pour qu'un JLabel le coupe en plusieurs lignes à la largeur donnée (en pixels).
     * Le HTML de Swing compte ses "px" environ 4/3 plus grands que les pixels de l'écran : on corrige.
     */
    public static String enHtml(String texte, int largeur) {
        int largeurHtml = largeur * 3 / 4;
        return "<html><body style='width: " + largeurHtml + "px'>" + texte + "</body></html>";
    }

    /** Encadré blanc à bord fin : sert à regrouper des informations. Disposition verticale. */
    public static JPanel creerCarte() {
        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBackground(FOND_CARTE);
        carte.setBorder(bordureCarte(BORDURE_CARTE, 1));
        carte.setAlignmentX(Component.LEFT_ALIGNMENT);
        return carte;
    }

    /**
     * À appeler une fois le contenu ajouté : l'encadré prend toute la largeur disponible
     * mais garde sa hauteur naturelle (dans un BoxLayout vertical).
     */
    public static void etirerEnLargeur(JComponent composant) {
        composant.setMaximumSize(new Dimension(Integer.MAX_VALUE, composant.getPreferredSize().height));
    }

    /** Bordure d'encadré : un trait de couleur et d'épaisseur données, puis une marge intérieure. */
    public static Border bordureCarte(Color couleur, int epaisseur) {
        int interieur = 10 - epaisseur;
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(couleur, epaisseur),
                BorderFactory.createEmptyBorder(interieur, interieur + 2, interieur, interieur + 2));
    }

    /** Bouton secondaire (fond blanc). */
    public static JButton creerBouton(String texte) {
        return creerBoutonColore(texte, BOUTON, BOUTON_SURVOL, TEXTE, BORDURE_CARTE);
    }

    /** Bouton principal (fond de la couleur d'accent) : l'action la plus importante de l'écran. */
    public static JButton creerBoutonPrincipal(String texte) {
        return creerBoutonColore(texte, ACCENT, ACCENT_SURVOL, TEXTE_SUR_ACCENT, ACCENT_SURVOL);
    }

    private static JButton creerBoutonColore(String texte, Color fond, Color fondSurvol, Color couleurTexte, Color bordure) {
        JButton bouton = new JButton(texte);
        bouton.setFont(POLICE_BOUTON);
        bouton.setForeground(couleurTexte);
        bouton.setBackground(fond);
        bouton.setFocusPainted(false);
        bouton.setContentAreaFilled(false);   // on dessine le fond nous-mêmes (setOpaque) : rendu identique partout
        bouton.setOpaque(true);
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bouton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bordure, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        Dimension taille = new Dimension(LARGEUR_BOUTON, HAUTEUR_BOUTON);
        bouton.setPreferredSize(taille);
        bouton.setMaximumSize(taille);
        bouton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Bouton désactivé : fond gris, pour qu'on voie tout de suite qu'il ne fait rien
        bouton.addPropertyChangeListener("enabled",
                e -> bouton.setBackground(bouton.isEnabled() ? fond : BOUTON_DESACTIVE));

        // Petit effet au survol de la souris
        bouton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (bouton.isEnabled()) bouton.setBackground(fondSurvol);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                bouton.setBackground(bouton.isEnabled() ? fond : BOUTON_DESACTIVE);
            }
        });
        return bouton;
    }

    /** Applique la police et les couleurs du thème à un champ (liste déroulante, case à cocher...). */
    public static void stylerChamp(JComponent champ) {
        champ.setFont(POLICE_TEXTE);
        champ.setForeground(TEXTE);
        if (champ instanceof JComboBox) {
            champ.setBackground(FOND_CARTE);
        } else {
            champ.setOpaque(false);   // cases à cocher / boutons radio : on voit le fond de l'encadré
        }
    }

    /** Petite icône ronde de couleur (devant le nom d'un joueur). */
    public static Icon creerPastille(Color couleur, int diametre) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(couleur);
                g2.fillOval(x, y, diametre, diametre);
                g2.setColor(CONTOUR_PION);
                g2.drawOval(x, y, diametre, diametre);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return diametre + 1; }

            @Override
            public int getIconHeight() { return diametre + 1; }
        };
    }
}
