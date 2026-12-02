package views;

import controller.Controller;

import java.awt.*;
import java.io.File;
import javax.swing.*;

public class Jeu extends JFrame {

    private final Color FOND_SOMBRE = new Color(33, 37, 41);
    private final Color FOND_PLATEAU = new Color(24, 27, 30);
    private final Color COULEUR_CASE = new Color(52, 58, 64);
    private final Color COULEUR_BORD_CASE = new Color(73, 80, 87);
    private final Color COULEUR_FENTE = new Color(24, 27, 30);
    private final Color ORANGE_LOGO = new Color(229, 78, 39);

    private Controller controller;
    private int taille;

    private JButton[][] cases;
    private JButton[][] mursHorizontaux;
    private JButton[][] mursVerticaux;
    private JPanel[][] intersections;

    public Jeu() {
        this(null, 9);
    }

    public Jeu(Controller controller) {
        this(controller, 9);
    }

    public Jeu(Controller controller, int taille) {
        this.controller = controller;
        this.taille = taille;

        setTitle("Quoridor - Partie");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1800, 1400);
        setResizable(true);
        setLocationRelativeTo(null);

        JPanel panelPrincipal = new JPanel(new GridBagLayout());
        panelPrincipal.setBackground(FOND_SOMBRE);

        JPanel panelPlateau = construirePlateau();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(40, 40, 40, 40);
        panelPrincipal.add(panelPlateau, gbc);

        setContentPane(panelPrincipal);
    }

    private JPanel construirePlateau() {
        JPanel panelPlateau = new JPanel(new GridBagLayout());
        panelPlateau.setBackground(FOND_PLATEAU);
        panelPlateau.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ORANGE_LOGO, 6),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        cases = new JButton[taille][taille];
        mursHorizontaux = new JButton[taille - 1][taille];
        mursVerticaux = new JButton[taille][taille - 1];
        intersections = new JPanel[taille - 1][taille - 1];

        int tailleCase = (taille <= 9) ? 100 : 84;
        int epaisseurMur = 24;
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
        // Les coordonnées (x, y) du bouton cliqué sont déjà connues directement ici
        // TODO : if (controller != null) controller.deplacerPion(new Coordonnees(x, y));
    }

    private void onClicMur(int x, int y, boolean vertical) {
        // Les coordonnées (x, y) et l'orientation de la fente cliquée sont déjà connues ici
        // TODO : if (controller != null) controller.placerMur(...);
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

    public void updatePions() {
        // TODO : rafraîchir l'affichage des pions sur cases[y][x]
    }

    public void updateMurs() {
        // TODO : rafraîchir l'affichage des murs sur mursHorizontaux / mursVerticaux / intersections
    }
}
