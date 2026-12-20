package controller;

import java.util.ArrayList;
import java.util.List;
import model.Coordonnees;
import model.Fantome;
import model.Joueur;
import model.ModeClassique;
import model.ModePacman;
import model.ModeStrategy;
import model.Mur;
import model.Pacman;
import model.Partie;
import model.Pion;
import model.Plateau;
import model.PlateauPacman;
import views.Fin;
import views.Jeu;
import views.Menu;
import views.Parametre;

public class Controller {
    private static final int TAILLE_PACMAN = 9;

    private Partie partie;

    private Menu menu;
    private Parametre parametre;
    private Jeu jeu;
    private Fin fin;

    public Controller() {
        this.menu = new Menu(this);
        this.parametre = new Parametre(this);
        this.fin = new Fin(this);
    }

    public void demarrer() {
        showMenu();
    }

    public void showMenu() {
        nettoyerVueJeu();
        parametre.setVisible(false);
        fin.setVisible(false);
        menu.setVisible(true);
    }

    public void showParametres() {
        nettoyerVueJeu();
        menu.setVisible(false);
        fin.setVisible(false);
        parametre.setVisible(true);
    }

    public void initPartiePacman() {
        nettoyerVueJeu();

        PlateauPacman plateau = new PlateauPacman(TAILLE_PACMAN);
        plateau.initialiserPacGommes();
        plateau.genererMursAleatoires();

        List<Joueur> joueurs = creerJoueursPacman(plateau);

        ModeStrategy strategy = new ModePacman();
        this.partie = new Partie(plateau, joueurs, strategy);

        this.jeu = new Jeu(this, TAILLE_PACMAN);
        plateau.addObserver(this.jeu);

        plateau.notifyObserversPions();
        plateau.notifyObserversMurs();

        menu.setVisible(false);
        parametre.setVisible(false);
        fin.setVisible(false);
        this.jeu.setVisible(true);
    }

    public void initPartie(int taille, int nbJoueurs, int nbMurs) {
        int tailleGrille = (taille == 11) ? 11 : 9;
        int nbJoueursEffectif = (nbJoueurs == 4) ? 4 : 2;
        int nbMursEffectif = (nbJoueursEffectif == 4) ? 5 : nbMurs;

        nettoyerVueJeu();

        Plateau plateau = new Plateau(tailleGrille);
        List<Joueur> joueurs = creerJoueursClassique(tailleGrille, nbJoueursEffectif, nbMursEffectif);
        for (Joueur joueur : joueurs) {
            plateau.ajouterPion(joueur.getPion());
        }

        ModeStrategy strategy = new ModeClassique();
        this.partie = new Partie(plateau, joueurs, strategy);

        this.jeu = new Jeu(this, tailleGrille);
        plateau.addObserver(this.jeu);

        // Synchronisation initiale de la vue via le patron Observer
        plateau.notifyObserversPions();
        plateau.notifyObserversMurs();

        menu.setVisible(false);
        parametre.setVisible(false);
        fin.setVisible(false);
        this.jeu.setVisible(true);
    }

    public void deplacerPion(int x, int y) {
        if (partie == null || partie.isPartieFinie()) {
            return;
        }

        boolean deplace = partie.deplacerPion(new Coordonnees(x, y));
        if (deplace && partie.isPartieFinie()) {
            showFin();
        }
    }

    public void placerMur(int x, int y, boolean vertical) {
        if (partie == null || partie.getPlateau() == null || partie.isPartieFinie() || estModePacman()) {
            return;
        }

        int taille = partie.getPlateau().getTaille();
        Coordonnees debut;
        Coordonnees finMur;
        if (vertical) {
            int yDebut = Math.min(y, taille - 2);
            debut = new Coordonnees(x + 1, yDebut);
            finMur = new Coordonnees(x + 1, yDebut + 2);
        } else {
            int xDebut = Math.min(x, taille - 2);
            debut = new Coordonnees(xDebut, y + 1);
            finMur = new Coordonnees(xDebut + 2, y + 1);
        }

        boolean place = partie.placerMur(debut, finMur);
        if (place && partie.isPartieFinie()) {
            showFin();
        }
    }

    public void showFin() {
        String nomVainqueur = (partie != null) ? partie.getNomVainqueur() : "";
        fin.setVainqueur(nomVainqueur);

        if (estModePacman() && partie != null && partie.getPlateau() != null) {
            Plateau plateau = partie.getPlateau();
            fin.afficherScoresPacman(plateau.getNbPacGommesMangees(), plateau.getScoreFantomes());
        } else {
            fin.masquerScoresPacman();
        }

        if (jeu != null) {
            jeu.setVisible(false);
        }
        menu.setVisible(false);
        parametre.setVisible(false);
        fin.setVisible(true);
    }

    public void rejouer() {
        if (estModePacman()) {
            initPartiePacman();
            return;
        }
        if (partie == null || partie.getPlateau() == null || partie.getJoueurs() == null || partie.getJoueurs().isEmpty()) {
            showParametres();
            return;
        }
        int taille = partie.getPlateau().getTaille();
        int nbJoueurs = partie.getJoueurs().size();
        Joueur premier = partie.getJoueurs().get(0);
        int nbMurs = premier.getNombreMursRestants() + premier.getNombreMursPlaces();
        initPartie(taille, nbJoueurs, nbMurs);
    }

    public boolean estModePacman() {
        return partie != null
                && partie.getStrategy() != null
                && "Pacman".equals(partie.getStrategy().getNomMode());
    }

    public List<int[]> getPositionsPions() {
        List<int[]> positions = new ArrayList<>();
        if (partie == null || partie.getJoueurs() == null) {
            return positions;
        }
        for (Joueur joueur : partie.getJoueurs()) {
            if (joueur != null && joueur.getPion() != null && !joueur.getPion().estElimine()
                    && joueur.getPion().getCoordonnees() != null) {
                Coordonnees c = joueur.getPion().getCoordonnees();
                positions.add(new int[] { c.getX(), c.getY() });
            } else {
                positions.add(null);
            }
        }
        return positions;
    }

    public List<String> getIconesPions() {
        List<String> icones = new ArrayList<>();
        if (estModePacman()) {
            icones.add("pacman.png");
            icones.add("fantome_orange.png");
            icones.add("fantome_bleu.png");
            icones.add("fantome_rouge.png");
            icones.add("fantome_rose.png");
        } else {
            icones.add("pion_jaune.png");
            icones.add("pion_bleu.png");
            icones.add("pion_rouge.png");
            icones.add("pion_vert.png");
        }
        return icones;
    }

    public List<int[]> getPositionsPacGommesRestantes() {
        List<int[]> positions = new ArrayList<>();
        if (partie == null || partie.getPlateau() == null) {
            return positions;
        }
        for (Coordonnees c : partie.getPlateau().getPositionsPacGommesRestantes()) {
            if (c != null) {
                positions.add(new int[] { c.getX(), c.getY() });
            }
        }
        return positions;
    }

    public int[] getPositionPionActif() {
        if (partie == null || partie.isPartieFinie()) {
            return null;
        }
        Joueur actif = partie.getJoueurActif();
        if (actif == null || actif.getPion() == null || actif.getPion().estElimine()
                || actif.getPion().getCoordonnees() == null) {
            return null;
        }
        Coordonnees c = actif.getPion().getCoordonnees();
        return new int[] { c.getX(), c.getY() };
    }

    public List<int[]> getDeplacementsValides() {
        List<int[]> resultat = new ArrayList<>();
        if (partie == null || partie.getPlateau() == null || partie.isPartieFinie()) {
            return resultat;
        }
        Joueur actif = partie.getJoueurActif();
        if (actif == null || actif.getPion() == null || actif.getPion().estElimine()) {
            return resultat;
        }
        List<Coordonnees> valides = actif.getPion().getDeplacementsValides(partie.getPlateau());
        if (valides != null) {
            for (Coordonnees c : valides) {
                if (c != null) {
                    resultat.add(new int[] { c.getX(), c.getY() });
                }
            }
        }
        return resultat;
    }

    public List<int[]> getCoordonneesMurs() {
        List<int[]> murs = new ArrayList<>();
        if (partie == null || partie.getPlateau() == null || partie.getPlateau().getListeMurs() == null) {
            return murs;
        }
        for (Mur mur : partie.getPlateau().getListeMurs()) {
            if (mur != null && mur.getCoordonnees() != null && mur.getCoordonneesFin() != null) {
                Coordonnees d = mur.getCoordonnees();
                Coordonnees f = mur.getCoordonneesFin();
                murs.add(new int[] { d.getX(), d.getY(), f.getX(), f.getY() });
            }
        }
        return murs;
    }

    public String getNomJoueurActif() {
        if (partie == null || partie.getJoueurActif() == null) {
            return "";
        }
        return partie.getJoueurActif().getNom();
    }

    public int getPasRestants() {
        return (partie != null) ? partie.getPasRestants() : 0;
    }

    public boolean estPacmanEnModeSuper() {
        if (partie == null || partie.getPlateau() == null) {
            return false;
        }
        return partie.getPlateau().estPacmanEnModeSuper();
    }

    public boolean estFantomeActifFrenetique() {
        if (partie == null || partie.getJoueurActif() == null || partie.getJoueurActif().getPion() == null) {
            return false;
        }
        return partie.getJoueurActif().getPion().estFrenetique();
    }

    public int getViesPacman() {
        if (partie == null || partie.getPlateau() == null) {
            return 0;
        }
        return partie.getPlateau().getNbViesPacman();
    }

    public int getNbPacGommesMangees() {
        if (partie == null || partie.getPlateau() == null) {
            return 0;
        }
        return partie.getPlateau().getNbPacGommesMangees();
    }

    public List<String> getInfosJoueursClassique() {
        List<String> infos = new ArrayList<>();
        if (partie == null || partie.getJoueurs() == null) {
            return infos;
        }
        for (Joueur j : partie.getJoueurs()) {
            if (j != null) {
                infos.add(j.getNom() + " — Murs : " + j.getNombreMursRestants()
                        + " restants (" + j.getNombreMursPlaces() + " placés) | Coups : "
                        + j.getNombreDeplacements());
            }
        }
        return infos;
    }

    private List<Joueur> creerJoueursPacman(PlateauPacman plateau) {
        List<Joueur> joueurs = new ArrayList<>();

        Pacman pacman = new Pacman(new Coordonnees(4, 4));
        Fantome orange = new Fantome(new Coordonnees(4, 0));
        Fantome bleu = new Fantome(new Coordonnees(0, 4));
        Fantome rouge = new Fantome(new Coordonnees(4, 8));
        Fantome rose = new Fantome(new Coordonnees(8, 4));

        plateau.ajouterPacman(pacman);
        plateau.ajouterFantome(orange);
        plateau.ajouterFantome(bleu);
        plateau.ajouterFantome(rouge);
        plateau.ajouterFantome(rose);

        joueurs.add(new Joueur("Pac-Man", pacman));
        joueurs.add(new Joueur("Fantôme Orange", orange));
        joueurs.add(new Joueur("Fantôme Bleu", bleu));
        joueurs.add(new Joueur("Fantôme Rouge", rouge));
        joueurs.add(new Joueur("Fantôme Rose", rose));

        return joueurs;
    }

    private List<Joueur> creerJoueursClassique(int taille, int nbJoueurs, int nbMursParJoueur) {
        List<Joueur> joueurs = new ArrayList<>();
        int milieu = taille / 2;

        if (nbJoueurs == 4) {
            joueurs.add(creerJoueur("Joueur 1 (Jaune)", new Coordonnees(milieu, taille - 1), nbMursParJoueur));
            joueurs.add(creerJoueur("Joueur 2 (Bleu)", new Coordonnees(0, milieu), nbMursParJoueur));
            joueurs.add(creerJoueur("Joueur 3 (Rouge)", new Coordonnees(milieu, 0), nbMursParJoueur));
            joueurs.add(creerJoueur("Joueur 4 (Vert)", new Coordonnees(taille - 1, milieu), nbMursParJoueur));
        } else {
            joueurs.add(creerJoueur("Joueur 1 (Jaune)", new Coordonnees(milieu, taille - 1), nbMursParJoueur));
            joueurs.add(creerJoueur("Joueur 2 (Bleu)", new Coordonnees(milieu, 0), nbMursParJoueur));
        }

        return joueurs;
    }

    private Joueur creerJoueur(String nom, Coordonnees depart, int nbMurs) {
        Pion pion = new Pion(depart);
        Joueur joueur = new Joueur(nom, pion);
        joueur.ajouterMur(nbMurs);
        return joueur;
    }

    private void nettoyerVueJeu() {
        if (jeu != null) {
            if (partie != null && partie.getPlateau() != null) {
                partie.getPlateau().removeObserver(jeu);
            }
            jeu.setVisible(false);
            jeu.dispose();
            jeu = null;
        }
    }
}
