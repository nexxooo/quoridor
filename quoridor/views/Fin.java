package views;

import controller.Controller;

import java.awt.*;
import javax.swing.*;

public class Fin extends JFrame {

    private final Color FOND_SOMBRE = new Color(33, 37, 41);
    private final Color JAUNE_LOGO = new Color(249, 214, 2);
    private final Color ORANGE_LOGO = new Color(229, 78, 39);

    private Controller controller;
    private JLabel lblVainqueur;
    private JLabel lblScorePacman;
    private JLabel lblScoreFantomes;
    private JButton btnRejouer;
    private JButton btnMenu;

    public Fin() {
        this(null, "");
    }

    public Fin(Controller controller) {
        this(controller, "");
    }

    public Fin(Controller controller, String vainqueur) {
        this.controller = controller;

        setTitle("Quoridor - Fin de partie");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(FOND_SOMBRE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        // Titre
        JLabel titre = new JLabel("FIN DE PARTIE");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 50f));
        titre.setForeground(JAUNE_LOGO);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 25, 0);
        panel.add(titre, gbc);

        // Vainqueur
        lblVainqueur = new JLabel();
        lblVainqueur.setFont(lblVainqueur.getFont().deriveFont(Font.BOLD, 30f));
        lblVainqueur.setForeground(Color.WHITE);
        setVainqueur(vainqueur);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(lblVainqueur, gbc);

        // Scores mode Pac-Man (masqués par défaut en mode classique)
        lblScorePacman = creerLabelScore();
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(lblScorePacman, gbc);

        lblScoreFantomes = creerLabelScore();
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 35, 0);
        panel.add(lblScoreFantomes, gbc);

        // Boutons
        btnRejouer = creerBouton("Rejouer");
        btnRejouer.addActionListener(e -> {
            // TODO : déléguer au controller pour recommencer une partie
        });

        btnMenu = creerBouton("Menu principal");
        btnMenu.addActionListener(e -> {
            // TODO : déléguer au controller pour revenir au menu
        });

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.ipadx = 140;
        gbc.ipady = 25;

        gbc.gridy = 4;
        gbc.insets = new Insets(10, 0, 20, 0);
        panel.add(btnRejouer, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(btnMenu, gbc);

        setContentPane(panel);
    }

    public void setVainqueur(String vainqueur) {
        if (vainqueur == null || vainqueur.isEmpty()) {
            lblVainqueur.setText("Partie terminée");
        } else {
            lblVainqueur.setText("Vainqueur : " + vainqueur);
        }
    }

    public void afficherScoresPacman(int pacGommesMangees, int pacmanMange) {
        lblScorePacman.setText("Score Pac-Man (Pac-gommes mangées) : " + pacGommesMangees);
        lblScoreFantomes.setText("Score Fantômes (Pac-Man mangé) : " + pacmanMange);
        lblScorePacman.setVisible(true);
        lblScoreFantomes.setVisible(true);
    }

    public void masquerScoresPacman() {
        lblScorePacman.setVisible(false);
        lblScoreFantomes.setVisible(false);
    }

    private JLabel creerLabelScore() {
        JLabel label = new JLabel();
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 22f));
        label.setForeground(Color.LIGHT_GRAY);
        label.setVisible(false);
        return label;
    }

    private JButton creerBouton(String texte) {
        JButton bouton = new JButton(texte);
        bouton.setFont(bouton.getFont().deriveFont(Font.BOLD, 24f));
        bouton.setBackground(JAUNE_LOGO);
        bouton.setForeground(FOND_SOMBRE);
        bouton.setBorder(BorderFactory.createLineBorder(ORANGE_LOGO, 4));
        bouton.setOpaque(true);
        bouton.setFocusPainted(false);
        return bouton;
    }
}
