package views;

import controller.Controller;

import java.awt.*;
import javax.swing.*;

public class Parametre extends JFrame {
    private final Color FOND_SOMBRE = new Color(33, 37, 41);
    private final Color JAUNE_LOGO = new Color(249, 214, 2);
    private final Color ORANGE_LOGO = new Color(229, 78, 39);

    private JRadioButton taille1;
    private JRadioButton taille2;
    private ButtonGroup grp1;

    private JRadioButton nbjoueur1;
    private JRadioButton nbjoueur2;
    private ButtonGroup grp2;

    private JLabel lblMurs;
    private JRadioButton nbmur1;
    private JRadioButton nbmur2;
    private JRadioButton nbmur3;
    private ButtonGroup grp3;

    private JButton valider;

    private Controller controller;
    private boolean modePacman;

    public Parametre(Controller controller) {
        this.controller = controller;
        this.modePacman = false;
        setTitle("Quoridor - Paramètres");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(FOND_SOMBRE);
        GridBagConstraints gbc = new GridBagConstraints();

        // Titre
        JLabel titre = new JLabel("PARAMÈTRES");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 50f));
        titre.setForeground(JAUNE_LOGO);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 50, 0);
        panel.add(titre, gbc);

        // Création des groupes de boutons radio
        taille1 = creerRadio("9x9", true);
        taille2 = creerRadio("11x11", false);
        grp1 = new ButtonGroup();
        grp1.add(taille1);
        grp1.add(taille2);

        nbjoueur1 = creerRadio("2 joueurs", true);
        nbjoueur2 = creerRadio("4 joueurs", false);
        grp2 = new ButtonGroup();
        grp2.add(nbjoueur1);
        grp2.add(nbjoueur2);
        nbjoueur1.addActionListener(e -> mettreAJourChoixMurs());
        nbjoueur2.addActionListener(e -> mettreAJourChoixMurs());

        nbmur1 = creerRadio("8", false);
        nbmur2 = creerRadio("10", true);
        nbmur3 = creerRadio("12", false);
        grp3 = new ButtonGroup();
        grp3.add(nbmur1);
        grp3.add(nbmur2);
        grp3.add(nbmur3);

        // Placement des lignes d'options
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        // Ligne 1 : Taille de la grille
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.insets = new Insets(18, 0, 18, 25);
        panel.add(creerLabel("Taille de la grille :"), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(18, 8, 18, 20);
        panel.add(taille1, gbc);

        gbc.gridx = 2;
        gbc.insets = new Insets(18, 8, 18, 20);
        panel.add(taille2, gbc);

        // Ligne 2 : Nombre de joueurs
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.insets = new Insets(18, 0, 18, 25);
        panel.add(creerLabel("Nombre de joueurs :"), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(18, 8, 18, 20);
        panel.add(nbjoueur1, gbc);

        gbc.gridx = 2;
        gbc.insets = new Insets(18, 8, 18, 20);
        panel.add(nbjoueur2, gbc);

        // Ligne 3 : Nombre de murs
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.insets = new Insets(18, 0, 18, 25);
        lblMurs = creerLabel("Nombre de murs :");
        panel.add(lblMurs, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(18, 8, 18, 20);
        panel.add(nbmur1, gbc);

        gbc.gridx = 2;
        gbc.insets = new Insets(18, 8, 18, 20);
        panel.add(nbmur2, gbc);

        gbc.gridx = 3;
        gbc.insets = new Insets(18, 8, 18, 0);
        panel.add(nbmur3, gbc);

        // Bouton Valider
        valider = new JButton("Valider");
        valider.setFont(valider.getFont().deriveFont(Font.BOLD, 28f));
        valider.setBackground(JAUNE_LOGO);
        valider.setForeground(FOND_SOMBRE);
        valider.setBorder(BorderFactory.createLineBorder(ORANGE_LOGO, 4));
        valider.setOpaque(true);
        valider.setFocusPainted(false);
        valider.addActionListener(e -> {
            if (controller != null) {
                int taille = taille1.isSelected() ? 9 : 11;
                int nbJoueurs = nbjoueur1.isSelected() ? 2 : 4;
                int nbMurs;
                if (nbJoueurs == 4) {
                    nbMurs = 5;
                } else if (nbmur1.isSelected()) {
                    nbMurs = 8;
                } else if (nbmur3.isSelected()) {
                    nbMurs = 12;
                } else {
                    nbMurs = 10;
                }
                controller.initPartie(taille, nbJoueurs, nbMurs, modePacman);
            }
        });

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.ipadx = 180;
        gbc.ipady = 30;
        gbc.insets = new Insets(55, 0, 0, 0);
        panel.add(valider, gbc);

        mettreAJourChoixMurs();
        setContentPane(panel);
    }

    public void setModePacman(boolean modePacman) {
        this.modePacman = modePacman;
        mettreAJourChoixMurs();
    }

    private void mettreAJourChoixMurs() {
        boolean actif = !modePacman && nbjoueur1.isSelected();
        nbmur1.setEnabled(actif);
        nbmur2.setEnabled(actif);
        nbmur3.setEnabled(actif);
        lblMurs.setForeground(actif ? JAUNE_LOGO : Color.GRAY);
        Color couleurTexte = actif ? Color.WHITE : Color.GRAY;
        nbmur1.setForeground(couleurTexte);
        nbmur2.setForeground(couleurTexte);
        nbmur3.setForeground(couleurTexte);
    }

    private JLabel creerLabel(String texte) {
        JLabel label = new JLabel(texte);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 26f));
        label.setForeground(JAUNE_LOGO);
        return label;
    }

    private JRadioButton creerRadio(String texte, boolean selectionne) {
        JRadioButton radio = new JRadioButton(texte, selectionne);
        radio.setFont(radio.getFont().deriveFont(Font.BOLD, 24f));
        radio.setIconTextGap(10);
        radio.setBackground(FOND_SOMBRE);
        radio.setForeground(Color.WHITE);
        radio.setOpaque(false);
        radio.setFocusPainted(false);
        return radio;
    }
}
