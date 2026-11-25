package views;

import controller.Controller;

import java.awt.*;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;


public class Menu extends JFrame {

    private static final Color FOND_SOMBRE = new Color(33, 37, 41);
    private static final Color JAUNE_LOGO = new Color(249, 214, 2);
    private static final Color ORANGE_LOGO = new Color(229, 78, 39);

    private Controller controller;
    private JButton btnModeNormal;
    private JButton btnModePacman;

    public Menu() {
        this(null);
    }

    public Menu(Controller controller) {
        this.controller = controller;

        setTitle("Quoridor - Menu");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(FOND_SOMBRE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        ImageIcon iconeLogo = chargerLogo();
        JLabel logo;
        if (iconeLogo != null) {
            logo = new JLabel(iconeLogo);
        } else {
            logo = new JLabel("QUORIDOR");
            logo.setFont(logo.getFont().deriveFont(52f));
            logo.setForeground(JAUNE_LOGO);
        }
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 50, 0);
        panel.add(logo, gbc);

        btnModeNormal = creerBouton("Mode Normal");
        btnModeNormal.addActionListener(e -> {
            // TODO : déléguer au controller le choix du mode normal
        });

        btnModePacman = creerBouton("Mode Pac-Man");
        btnModePacman.addActionListener(e -> {
            // TODO : déléguer au controller le choix du mode Pac-Man
        });

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.ipadx = 140;
        gbc.ipady = 30;

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(btnModeNormal, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(btnModePacman, gbc);

        setContentPane(panel);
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

    private ImageIcon chargerLogo() {
        File fichier = new File("img/logo_pacman.png");
        if (!fichier.exists()) {
            fichier = new File("../img/logo_pacman.png");
        }
        if (fichier.exists()) {
            return new ImageIcon(fichier.getPath());
        }
        return null;
    }
}
