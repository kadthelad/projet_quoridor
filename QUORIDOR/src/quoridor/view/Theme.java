package quoridor.view;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Toute l'apparence de l'interface : images, couleurs, polices, tailles et disposition.
 * Pour changer le style du jeu, on ne modifie que cette classe.
 */
public final class Theme {

    private Theme() { }

    // ===== Fenêtre et disposition =====
    public static final String TITRE_FENETRE = "Quoridor";
    public static final int LARGEUR_FENETRE = 1050;
    public static final int HAUTEUR_FENETRE = 780;
    public static final int LARGEUR_MIN_FENETRE = 820;
    public static final int HAUTEUR_MIN_FENETRE = 620;
    public static final String POSITION_PANNEAU_INFOS = BorderLayout.EAST;   // ou BorderLayout.WEST
    public static final int LARGEUR_PANNEAU_INFOS = 280;
    public static final int MARGE_ECRAN = 18;
    public static final int ESPACEMENT = 12;
    public static final int MARGE_PLATEAU = 14;
    public static final double RATIO_EPAISSEUR_MUR = 0.22;   // épaisseur d'un mur / taille d'une case
    public static final double TAILLE_PION = 0.85;           // part de la case occupée par un pion
    public static final double TAILLE_ANCIENNE_POSITION = 0.8;
    public static final int LARGEUR_BOUTON = 260;
    public static final int HAUTEUR_BOUTON = 42;

    // ===== Images (dossier src/quoridor/view/images) =====
    public static final String[] IMAGES_PIONS = {
            "classique/Pion_Bleu.png", "classique/Pion_Rouge.png", "classique/Pion_Vert.png", "classique/Pion_Orange.png"
    };
    public static final String[] IMAGES_FANTOMES = {   // Blinky, Pinky, Inky, Clyde
            "pacman/Fantome_Rouge.png", "pacman/Fantome_Rose.png", "pacman/Fantome_Bleu.png", "pacman/Fantome_Orange.png"
    };
    public static final String IMAGE_FANTOME_FAIBLE = "pacman/Fantome_Faible.png";
    public static final String IMAGE_PACMAN = "pacman/Pac-Man.png";
    public static final String IMAGE_PAC_GOMME = "pacman/Pac-Gomme.png";
    public static final String IMAGE_MUR_HORIZONTAL = "Mur.png";
    public static final String IMAGE_MUR_VERTICAL = "Mur_Vertical.png";
    public static final String IMAGE_ANCIENNE_POSITION = "Point_Deplacement.png";

    // ===== Couleurs générales =====
    public static final Color FOND = new Color(244, 241, 234);
    public static final Color FOND_CARTE = Color.WHITE;
    public static final Color BORDURE_CARTE = new Color(221, 213, 199);
    public static final Color TEXTE = new Color(38, 38, 38);
    public static final Color TEXTE_DISCRET = new Color(112, 108, 100);
    public static final Color ACCENT = new Color(47, 111, 176);
    public static final Color ACCENT_SURVOL = new Color(33, 89, 148);
    public static final Color TEXTE_SUR_ACCENT = Color.WHITE;
    public static final Color BOUTON = Color.WHITE;
    public static final Color BOUTON_SURVOL = new Color(236, 231, 221);
    public static final Color BOUTON_DESACTIVE = new Color(214, 210, 203);
    public static final Color ERREUR = new Color(186, 48, 38);
    public static final Color TEXTE_BONUS = new Color(160, 90, 10);

    // ===== Plateau classique =====
    public static final Color PLATEAU_RAINURE = new Color(183, 152, 108);
    public static final Color PLATEAU_CASE = new Color(238, 222, 190);
    public static final Color PLATEAU_MUR = new Color(125, 87, 60);         // si l'image du mur manque
    public static final Color MUR_DERNIER = new Color(255, 140, 0, 140);    // posé par-dessus le dernier mur
    public static final Color APERCU_MUR_VALIDE = new Color(46, 160, 67, 170);
    public static final Color APERCU_MUR_INVALIDE = new Color(200, 45, 40, 130);
    public static final Color APERCU_MUR_RETRAIT = new Color(230, 126, 34, 170);
    public static final Color CASE_POSSIBLE = new Color(46, 150, 70, 150);
    public static final Color ANCIENNE_POSITION = new Color(112, 112, 112);  // si l'image du point manque
    public static final Color HALO_JOUEUR_ACTIF = new Color(255, 196, 0);
    public static final Color[] COULEURS_JOUEURS = {   // mêmes couleurs que les images des pions
            new Color(0, 112, 248), new Color(216, 48, 40), new Color(0, 200, 88), new Color(248, 96, 32)
    };

    // ===== Plateau Pac-Man =====
    public static final Color PACMAN_RAINURE = new Color(10, 10, 28);
    public static final Color PACMAN_CASE = new Color(30, 30, 66);
    public static final Color PACMAN_MUR = new Color(60, 110, 240);
    public static final Color PACMAN_CASE_POSSIBLE = new Color(120, 230, 140, 170);
    public static final Color PACMAN = new Color(240, 232, 0);
    public static final Color PAC_GOMME = new Color(255, 236, 205);
    public static final Color[] COULEURS_FANTOMES = {
            new Color(248, 0, 0), new Color(248, 80, 248), new Color(72, 176, 248), new Color(248, 144, 80)
    };

    // ===== Polices =====
    public static final String NOM_POLICE = "SansSerif";
    public static final Font POLICE_TITRE = new Font(NOM_POLICE, Font.BOLD, 44);
    public static final Font POLICE_SOUS_TITRE = new Font(NOM_POLICE, Font.BOLD, 20);
    public static final Font POLICE_TEXTE = new Font(NOM_POLICE, Font.PLAIN, 15);
    public static final Font POLICE_TEXTE_GRAS = new Font(NOM_POLICE, Font.BOLD, 15);
    public static final Font POLICE_PETITE = new Font(NOM_POLICE, Font.PLAIN, 13);
    public static final Font POLICE_BOUTON = new Font(NOM_POLICE, Font.BOLD, 15);

    // ===== Chargement des images =====

    private static final Map<String, BufferedImage> s_images = new HashMap<>();

    /** Image du dossier view/images, chargée une seule fois ; null si elle est introuvable. */
    public static BufferedImage image(String nom) {
        if (!s_images.containsKey(nom)) {
            s_images.put(nom, chargerImage(nom));
        }
        return s_images.get(nom);
    }

    private static BufferedImage chargerImage(String nom) {
        URL url = Theme.class.getResource("images/" + nom);
        try {
            if (url != null) return ImageIO.read(url);
        } catch (IOException e) {
            System.err.println("Image illisible : images/" + nom + " (" + e.getMessage() + ")");
            return null;
        }
        System.err.println("Image introuvable : quoridor/view/images/" + nom);
        return null;
    }

    // ===== Fabriques de composants =====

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

    /** Texte coupé automatiquement en plusieurs lignes à la largeur donnée (en pixels). */
    public static JLabel creerTexteMultiligne(String texte, int largeur) {
        return creerLabel(enHtml(texte, largeur), POLICE_PETITE, TEXTE_DISCRET);
    }

    /** Le HTML de Swing compte ses "px" environ 4/3 plus grands que les pixels de l'écran, d'où le * 3 / 4. */
    public static String enHtml(String texte, int largeur) {
        int largeurHtml = largeur * 3 / 4;
        return "<html><body style='width: " + largeurHtml + "px'>" + texte + "</body></html>";
    }

    /** Encadré blanc à bord fin, disposition verticale. */
    public static JPanel creerCarte() {
        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBackground(FOND_CARTE);
        carte.setBorder(bordureCarte(BORDURE_CARTE, 1));
        carte.setAlignmentX(Component.LEFT_ALIGNMENT);
        return carte;
    }

    /** Dans un BoxLayout vertical : prend toute la largeur mais garde sa hauteur naturelle. */
    public static void etirerEnLargeur(JComponent composant) {
        composant.setMaximumSize(new Dimension(Integer.MAX_VALUE, composant.getPreferredSize().height));
    }

    public static Border bordureCarte(Color couleur, int epaisseur) {
        int interieur = 10 - epaisseur;
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(couleur, epaisseur),
                BorderFactory.createEmptyBorder(interieur, interieur + 2, interieur, interieur + 2));
    }

    public static JButton creerBouton(String texte) {
        return creerBoutonColore(texte, BOUTON, BOUTON_SURVOL, TEXTE, BORDURE_CARTE);
    }

    /** Bouton de l'action principale de l'écran. */
    public static JButton creerBoutonPrincipal(String texte) {
        return creerBoutonColore(texte, ACCENT, ACCENT_SURVOL, TEXTE_SUR_ACCENT, ACCENT_SURVOL);
    }

    private static JButton creerBoutonColore(String texte, Color fond, Color fondSurvol, Color couleurTexte, Color bordure) {
        JButton bouton = new JButton(texte);
        bouton.setFont(POLICE_BOUTON);
        bouton.setForeground(couleurTexte);
        bouton.setBackground(fond);
        bouton.setFocusPainted(false);
        bouton.setContentAreaFilled(false);   // fond peint par setOpaque : même rendu sur tous les systèmes
        bouton.setOpaque(true);
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bouton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bordure, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        Dimension taille = new Dimension(LARGEUR_BOUTON, HAUTEUR_BOUTON);
        bouton.setPreferredSize(taille);
        bouton.setMaximumSize(taille);
        bouton.setAlignmentX(Component.CENTER_ALIGNMENT);

        bouton.addPropertyChangeListener("enabled",
                e -> bouton.setBackground(bouton.isEnabled() ? fond : BOUTON_DESACTIVE));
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

    /** Police et couleurs du thème pour une liste déroulante, une case à cocher ou un bouton radio. */
    public static void stylerChamp(JComponent champ) {
        champ.setFont(POLICE_TEXTE);
        champ.setForeground(TEXTE);
        if (champ instanceof JComboBox) {
            champ.setBackground(FOND_CARTE);
        } else {
            champ.setOpaque(false);
        }
    }

    /** Petite icône ronde de couleur, devant le nom d'un joueur. */
    public static Icon creerPastille(Color couleur, int diametre) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(couleur);
                g2.fillOval(x, y, diametre, diametre);
                g2.setColor(BORDURE_CARTE.darker());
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
