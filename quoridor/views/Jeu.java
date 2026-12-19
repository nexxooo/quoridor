package views;

import controller.Controller;
import model.Coordonnees;
import model.Mur;
import model.Observer;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class Jeu extends JFrame implements Observer {

    private final Color FOND_SOMBRE = new Color(33, 37, 41);
    private final Color FOND_PLATEAU = new Color(24, 27, 30);
    private final Color COULEUR_CASE = new Color(52, 58, 64);
    private final Color COULEUR_CASE_VALIDE = new Color(75, 88, 102);
    private final Color COULEUR_BORD_CASE = new Color(73, 80, 87);
    private final Color COULEUR_FENTE = new Color(24, 27, 30);
    private final Color JAUNE_LOGO = new Color(249, 214, 2);
    private final Color ORANGE_LOGO = new Color(229, 78, 39);

    private Controller controller;
    private int taille;

    private JButton[][] cases;
    private JButton[][] mursHorizontaux;
    private JButton[][] mursVerticaux;
    private JPanel[][] intersections;

    private JLabel lblTitreMode;
    private JLabel lblJoueurActif;
    private JLabel lblPasRestants;
    private JLabel lblStatutSpecial;
    private JLabel lblViesPacman;
    private JLabel lblPacGommes;
    private JPanel panelStatsClassique;

    public Jeu(Controller controller, int taille) {
        this.controller = controller;
        this.taille = taille;

        setTitle("Quoridor - Partie");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        JPanel panelPrincipal = new JPanel(new GridBagLayout());
        panelPrincipal.setBackground(FOND_SOMBRE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel panelPlateau = construirePlateau();
        gbc.gridx = 0;
        gbc.insets = new Insets(25, 25, 25, 20);
        panelPrincipal.add(panelPlateau, gbc);

        JPanel panelInfos = construirePanelInfos();
        gbc.gridx = 1;
        gbc.insets = new Insets(25, 10, 25, 25);
        panelPrincipal.add(panelInfos, gbc);

        setContentPane(panelPrincipal);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel construirePlateau() {
        JPanel panelPlateau = new JPanel(new GridBagLayout());
        panelPlateau.setBackground(FOND_PLATEAU);
        panelPlateau.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ORANGE_LOGO, 5),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        cases = new JButton[taille][taille];
        mursHorizontaux = new JButton[taille - 1][taille];
        mursVerticaux = new JButton[taille][taille - 1];
        intersections = new JPanel[taille - 1][taille - 1];

        int tailleCase = (taille <= 9) ? 84 : 74;
        int epaisseurMur = 18;
        int tailleGrille = 2 * taille - 1;

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.NONE;

        for (int ligne = 0; ligne < tailleGrille; ligne++) {
            for (int col = 0; col < tailleGrille; col++) {
                gbc.gridx = col;
                gbc.gridy = ligne;

                boolean lignePaire = (ligne % 2 == 0);
                boolean colPaire = (col % 2 == 0);
                int y = ligne / 2;
                int x = col / 2;

                if (lignePaire && colPaire) {
                    cases[y][x] = creerCase(x, y, tailleCase);
                    panelPlateau.add(cases[y][x], gbc);
                } else if (lignePaire) {
                    mursVerticaux[y][x] = creerFenteMur(epaisseurMur, tailleCase, x, y, true);
                    panelPlateau.add(mursVerticaux[y][x], gbc);
                } else if (colPaire) {
                    mursHorizontaux[y][x] = creerFenteMur(tailleCase, epaisseurMur, x, y, false);
                    panelPlateau.add(mursHorizontaux[y][x], gbc);
                } else {
                    intersections[y][x] = creerIntersection(epaisseurMur);
                    panelPlateau.add(intersections[y][x], gbc);
                }
            }
        }

        return panelPlateau;
    }

    private JPanel construirePanelInfos() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(FOND_PLATEAU);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ORANGE_LOGO, 4),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        Dimension dim = new Dimension(330, 520);
        panel.setPreferredSize(dim);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        lblTitreMode = new JLabel("QUORIDOR", SwingConstants.CENTER);
        lblTitreMode.setFont(lblTitreMode.getFont().deriveFont(Font.BOLD, 26f));
        lblTitreMode.setForeground(JAUNE_LOGO);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(lblTitreMode, gbc);

        JLabel lblTourTitre = new JLabel("Tour actuel :", SwingConstants.CENTER);
        lblTourTitre.setFont(lblTourTitre.getFont().deriveFont(Font.PLAIN, 16f));
        lblTourTitre.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(lblTourTitre, gbc);

        lblJoueurActif = new JLabel("-", SwingConstants.CENTER);
        lblJoueurActif.setFont(lblJoueurActif.getFont().deriveFont(Font.BOLD, 22f));
        lblJoueurActif.setForeground(Color.WHITE);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(lblJoueurActif, gbc);

        lblPasRestants = new JLabel("", SwingConstants.CENTER);
        lblPasRestants.setFont(lblPasRestants.getFont().deriveFont(Font.BOLD, 18f));
        lblPasRestants.setForeground(JAUNE_LOGO);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(lblPasRestants, gbc);

        lblStatutSpecial = new JLabel(" ", SwingConstants.CENTER);
        lblStatutSpecial.setFont(lblStatutSpecial.getFont().deriveFont(Font.BOLD, 17f));
        lblStatutSpecial.setForeground(ORANGE_LOGO);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 18, 0);
        panel.add(lblStatutSpecial, gbc);

        lblViesPacman = new JLabel("", SwingConstants.CENTER);
        lblViesPacman.setFont(lblViesPacman.getFont().deriveFont(Font.BOLD, 19f));
        lblViesPacman.setForeground(Color.WHITE);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(lblViesPacman, gbc);

        lblPacGommes = new JLabel("", SwingConstants.CENTER);
        lblPacGommes.setFont(lblPacGommes.getFont().deriveFont(Font.BOLD, 19f));
        lblPacGommes.setForeground(Color.WHITE);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(lblPacGommes, gbc);

        panelStatsClassique = new JPanel(new GridBagLayout());
        panelStatsClassique.setBackground(FOND_PLATEAU);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(panelStatsClassique, gbc);

        JButton btnMenu = new JButton("Menu principal");
        btnMenu.setFont(btnMenu.getFont().deriveFont(Font.BOLD, 18f));
        btnMenu.setBackground(JAUNE_LOGO);
        btnMenu.setForeground(FOND_SOMBRE);
        btnMenu.setBorder(BorderFactory.createLineBorder(ORANGE_LOGO, 3));
        btnMenu.setOpaque(true);
        btnMenu.setFocusPainted(false);
        btnMenu.addActionListener(e -> {
            if (controller != null) {
                controller.showMenu();
            }
        });
        gbc.gridy = 8;
        gbc.ipady = 14;
        gbc.insets = new Insets(10, 0, 0, 0);
        panel.add(btnMenu, gbc);

        return panel;
    }

    private JButton creerCase(int x, int y, int tailleCase) {
        JButton btnCase = new JButton();
        Dimension dim = new Dimension(tailleCase, tailleCase);
        btnCase.setPreferredSize(dim);
        btnCase.setMinimumSize(dim);
        btnCase.setMaximumSize(dim);
        btnCase.setBackground(COULEUR_CASE);
        btnCase.setBorder(BorderFactory.createLineBorder(COULEUR_BORD_CASE, 1));
        btnCase.setMargin(new Insets(0, 0, 0, 0));
        btnCase.setOpaque(true);
        btnCase.setFocusPainted(false);
        btnCase.addActionListener(e -> onClicCase(x, y));
        return btnCase;
    }

    private JButton creerFenteMur(int largeur, int hauteur, int x, int y, boolean vertical) {
        JButton btnMur = new JButton();
        Dimension dim = new Dimension(largeur, hauteur);
        btnMur.setPreferredSize(dim);
        btnMur.setMinimumSize(dim);
        btnMur.setMaximumSize(dim);
        btnMur.setBackground(COULEUR_FENTE);
        btnMur.setBorder(BorderFactory.createEmptyBorder());
        btnMur.setMargin(new Insets(0, 0, 0, 0));
        btnMur.setOpaque(true);
        btnMur.setFocusPainted(false);
        btnMur.addActionListener(e -> onClicMur(x, y, vertical));
        return btnMur;
    }

    private JPanel creerIntersection(int epaisseurMur) {
        JPanel inter = new JPanel();
        Dimension dim = new Dimension(epaisseurMur, epaisseurMur);
        inter.setPreferredSize(dim);
        inter.setMinimumSize(dim);
        inter.setMaximumSize(dim);
        inter.setBackground(COULEUR_FENTE);
        return inter;
    }

    private void onClicCase(int x, int y) {
        if (controller != null) {
            controller.deplacerPion(new Coordonnees(x, y));
        }
    }

    private void onClicMur(int x, int y, boolean vertical) {
        if (controller == null || controller.estModePacman()) {
            return;
        }
        Coordonnees debut;
        Coordonnees fin;
        if (vertical) {
            int yDebut = Math.min(y, taille - 2);
            debut = new Coordonnees(x + 1, yDebut);
            fin = new Coordonnees(x + 1, yDebut + 2);
        } else {
            int xDebut = Math.min(x, taille - 2);
            debut = new Coordonnees(xDebut, y + 1);
            fin = new Coordonnees(xDebut + 2, y + 1);
        }
        controller.placerMur(debut, fin);
    }

    public void placerPion(int x, int y, String nomImage) {
        if (estDansGrille(x, y)) {
            cases[y][x].setIcon(chargerIcone(nomImage));
        }
    }

    public void retirerPion(int x, int y) {
        if (estDansGrille(x, y)) {
            cases[y][x].setIcon(null);
        }
    }

    public void viderPions() {
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                cases[y][x].setIcon(null);
            }
        }
    }

    private boolean estDansGrille(int x, int y) {
        return x >= 0 && x < taille && y >= 0 && y < taille;
    }

    private ImageIcon chargerIcone(String nomFichier) {
        File fichier = new File("img/" + nomFichier);
        if (!fichier.exists()) {
            fichier = new File("../img/" + nomFichier);
        }
        if (fichier.exists()) {
            return new ImageIcon(fichier.getPath());
        }
        return null;
    }

    @Override
    public void updatePions() {
        if (controller == null) {
            return;
        }

        viderPions();

        if (controller.estModePacman()) {
            for (Coordonnees c : controller.getPositionsPacGommesRestantes()) {
                if (c != null) {
                    placerPion(c.getX(), c.getY(), "pacgomme.png");
                }
            }
        }

        List<Coordonnees> positions = controller.getPositionsPions();
        List<String> icones = controller.getIconesPions();
        for (int i = 0; i < positions.size(); i++) {
            Coordonnees c = positions.get(i);
            if (c != null && !icones.isEmpty()) {
                placerPion(c.getX(), c.getY(), icones.get(i % icones.size()));
            }
        }

        rafraichirSurlignageCases();
        rafraichirInfos();
    }

    @Override
    public void updateMurs() {
        if (controller == null) {
            return;
        }

        for (int y = 0; y < taille - 1; y++) {
            for (int x = 0; x < taille; x++) {
                mursHorizontaux[y][x].setBackground(COULEUR_FENTE);
            }
        }
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille - 1; x++) {
                mursVerticaux[y][x].setBackground(COULEUR_FENTE);
            }
        }
        for (int y = 0; y < taille - 1; y++) {
            for (int x = 0; x < taille - 1; x++) {
                intersections[y][x].setBackground(COULEUR_FENTE);
            }
        }

        for (Mur mur : controller.getListeMurs()) {
            if (mur == null || mur.getCoordonnees() == null || mur.getCoordonneesFin() == null) {
                continue;
            }
            Coordonnees d = mur.getCoordonnees();
            Coordonnees f = mur.getCoordonneesFin();

            if (d.getY() == f.getY()) {
                int ySlot = d.getY() - 1;
                int xStart = Math.min(d.getX(), f.getX());
                if (ySlot >= 0 && ySlot < taille - 1 && xStart >= 0 && xStart + 1 < taille) {
                    mursHorizontaux[ySlot][xStart].setBackground(ORANGE_LOGO);
                    mursHorizontaux[ySlot][xStart + 1].setBackground(ORANGE_LOGO);
                    intersections[ySlot][xStart].setBackground(ORANGE_LOGO);
                }
            } else if (d.getX() == f.getX()) {
                int xSlot = d.getX() - 1;
                int yStart = Math.min(d.getY(), f.getY());
                if (xSlot >= 0 && xSlot < taille - 1 && yStart >= 0 && yStart + 1 < taille) {
                    mursVerticaux[yStart][xSlot].setBackground(ORANGE_LOGO);
                    mursVerticaux[yStart + 1][xSlot].setBackground(ORANGE_LOGO);
                    intersections[yStart][xSlot].setBackground(ORANGE_LOGO);
                }
            }
        }

        rafraichirSurlignageCases();
        rafraichirInfos();
    }

    private void rafraichirInfos() {
        if (controller == null) {
            return;
        }

        lblJoueurActif.setText(controller.getNomJoueurActif());

        if (controller.estModePacman()) {
            lblTitreMode.setText("MODE PAC-MAN");
            lblPasRestants.setText("Pas restants : " + controller.getPasRestants());
            lblPasRestants.setVisible(true);

            if (controller.estFantomeActifFrenetique()) {
                lblStatutSpecial.setText("MODE FRÉNÉTIQUE ! (2 cases)");
                lblStatutSpecial.setForeground(ORANGE_LOGO);
            } else if (controller.estPacmanEnModeSuper()) {
                lblStatutSpecial.setText("MODE SUPER ACTIF !");
                lblStatutSpecial.setForeground(JAUNE_LOGO);
            } else {
                lblStatutSpecial.setText(" ");
            }
            lblStatutSpecial.setVisible(true);

            lblViesPacman.setText("Vies Pac-Man : " + controller.getViesPacman() + " / 3");
            lblViesPacman.setVisible(true);

            lblPacGommes.setText("Pac-gommes : " + controller.getNbPacGommesMangees() + " / 4");
            lblPacGommes.setVisible(true);

            panelStatsClassique.setVisible(false);
        } else {
            lblTitreMode.setText("MODE CLASSIQUE");
            lblPasRestants.setVisible(false);
            lblStatutSpecial.setVisible(false);
            lblViesPacman.setVisible(false);
            lblPacGommes.setVisible(false);

            panelStatsClassique.removeAll();
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(4, 0, 4, 0);

            List<String> infos = controller.getInfosJoueursClassique();
            for (int i = 0; i < infos.size(); i++) {
                JLabel lbl = new JLabel(infos.get(i));
                lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN, 13f));
                lbl.setForeground(Color.LIGHT_GRAY);
                gbc.gridy = i;
                panelStatsClassique.add(lbl, gbc);
            }
            panelStatsClassique.setVisible(true);
            panelStatsClassique.revalidate();
            panelStatsClassique.repaint();
        }
    }

    private void rafraichirSurlignageCases() {
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                cases[y][x].setBackground(COULEUR_CASE);
                cases[y][x].setBorder(BorderFactory.createLineBorder(COULEUR_BORD_CASE, 1));
            }
        }

        if (controller == null) {
            return;
        }

        Coordonnees pos = controller.getPositionPionActif();
        if (pos != null && estDansGrille(pos.getX(), pos.getY())) {
            cases[pos.getY()][pos.getX()].setBorder(BorderFactory.createLineBorder(JAUNE_LOGO, 3));
        }

        List<Coordonnees> valides = controller.getDeplacementsValides();
        for (Coordonnees c : valides) {
            if (c != null && estDansGrille(c.getX(), c.getY())) {
                cases[c.getY()][c.getX()].setBackground(COULEUR_CASE_VALIDE);
                cases[c.getY()][c.getX()].setBorder(BorderFactory.createLineBorder(JAUNE_LOGO, 2));
            }
        }
    }
}
