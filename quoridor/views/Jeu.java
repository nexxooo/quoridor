package views;

import controller.Controller;
import model.Coordonnees;
import model.Mur;
import model.Observer;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class Jeu extends JFrame implements Observer {

    private final Color FOND_SOMBRE = new Color(33, 37, 41);
    private final Color FOND_PLATEAU = new Color(24, 27, 30);
    private final Color COULEUR_CASE = new Color(52, 58, 64);
    private final Color COULEUR_CASE_VALIDE = new Color(75, 88, 102);
    private final Color COULEUR_BORD_CASE = new Color(73, 80, 87);
    private final Color COULEUR_FENTE = new Color(24, 27, 30);
    private final Color JAUNE_LOGO = new Color(249, 214, 2);
    private final Color ORANGE_LOGO = new Color(229, 78, 39);

    private static final String[] ICONES_PIONS = {
            "pion_jaune.png",
            "pion_bleu.png",
            "pion_rouge.png",
            "pion_vert.png"
    };

    private Controller controller;
    private int taille;

    private JButton[][] cases;
    private JButton[][] mursHorizontaux;
    private JButton[][] mursVerticaux;
    private JPanel[][] intersections;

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
        if (controller != null) {
            controller.deplacerPion(new Coordonnees(x, y));
        }
    }

    private void onClicMur(int x, int y, boolean vertical) {
        if (controller == null) {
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
        List<Coordonnees> positions = controller.getPositionsPions();
        for (int i = 0; i < positions.size(); i++) {
            Coordonnees c = positions.get(i);
            if (c != null) {
                placerPion(c.getX(), c.getY(), ICONES_PIONS[i % ICONES_PIONS.length]);
            }
        }

        rafraichirSurlignageCases();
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
