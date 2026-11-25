package views;

import controller.Controller;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Menu extends JFrame {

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
        }
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 50, 0);
        panel.add(logo, gbc);

        btnModeNormal = new JButton("Mode Normal");
        btnModeNormal.setFont(btnModeNormal.getFont().deriveFont(24f));
        btnModeNormal.addActionListener(e -> {
            // TODO : déléguer au controller le choix du mode normal
        });

        btnModePacman = new JButton("Mode Pac-Man");
        btnModePacman.setFont(btnModePacman.getFont().deriveFont(24f));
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
