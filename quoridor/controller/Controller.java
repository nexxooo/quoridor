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
import model.PacGomme;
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
    private boolean modePacmanActif;

    private Menu menu;
    private Parametre parametre;
    private Jeu jeu;
    private Fin fin;

    public Controller() {
        this.modePacmanActif = false;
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
        this.modePacmanActif = true;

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
        this.modePacmanActif = false;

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

    public void deplacerPion(Coordonnees cible) {
        if (partie == null || cible == null || partie.isPartieFinie()) {
            return;
        }

        boolean deplace = partie.deplacerPion(cible);
        if (deplace && partie.isPartieFinie()) {
            showFin();
        }
    }

    public void placerMur(Coordonnees debut, Coordonnees fin) {
        if (partie == null || debut == null || fin == null || partie.isPartieFinie() || modePacmanActif) {
            return;
        }

        boolean place = partie.placerMur(debut, fin);
        if (place && partie.isPartieFinie()) {
            showFin();
        }
    }

    public void showFin() {
        String nomVainqueur = (partie != null) ? partie.getNomVainqueur() : "";
        fin.setVainqueur(nomVainqueur);

        if (estModePacman() && partie != null && partie.getPlateau() instanceof PlateauPacman) {
            PlateauPacman pp = (PlateauPacman) partie.getPlateau();
            fin.afficherScoresPacman(pp.getNbPacGommesMangees(), pp.getScoreFantomes());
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
        if (modePacmanActif) {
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
        return modePacmanActif;
    }

    public List<Coordonnees> getPositionsPions() {
        List<Coordonnees> positions = new ArrayList<>();
        if (partie == null || partie.getJoueurs() == null) {
            return positions;
        }
        for (Joueur joueur : partie.getJoueurs()) {
            if (joueur != null && joueur.getPion() != null && !joueur.getPion().estElimine()) {
                positions.add(joueur.getPion().getCoordonnees());
            } else {
                positions.add(null);
            }
        }
        return positions;
    }

    public List<String> getIconesPions() {
        List<String> icones = new ArrayList<>();
        if (modePacmanActif) {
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

    public List<Coordonnees> getPositionsPacGommesRestantes() {
        List<Coordonnees> positions = new ArrayList<>();
        if (!modePacmanActif || partie == null || !(partie.getPlateau() instanceof PlateauPacman)) {
            return positions;
        }
        PlateauPacman pp = (PlateauPacman) partie.getPlateau();
        for (PacGomme gomme : pp.getListePacGomme()) {
            if (gomme != null && !gomme.estMangee() && gomme.getCoordonnees() != null) {
                positions.add(gomme.getCoordonnees());
            }
        }
        return positions;
    }

    public Coordonnees getPositionPionActif() {
        if (partie == null || partie.isPartieFinie()) {
            return null;
        }
        Joueur actif = partie.getJoueurActif();
        if (actif == null || actif.getPion() == null || actif.getPion().estElimine()) {
            return null;
        }
        return actif.getPion().getCoordonnees();
    }

    public List<Coordonnees> getDeplacementsValides() {
        if (partie == null || partie.getPlateau() == null || partie.isPartieFinie()) {
            return new ArrayList<>();
        }
        Joueur actif = partie.getJoueurActif();
        if (actif == null || actif.getPion() == null || actif.getPion().estElimine()) {
            return new ArrayList<>();
        }
        List<Coordonnees> valides = actif.getPion().getDeplacementsValides(partie.getPlateau());
        return (valides != null) ? valides : new ArrayList<>();
    }

    public List<Mur> getListeMurs() {
        if (partie == null || partie.getPlateau() == null || partie.getPlateau().getListeMurs() == null) {
            return new ArrayList<>();
        }
        return partie.getPlateau().getListeMurs();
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
        if (!modePacmanActif || partie == null || !(partie.getPlateau() instanceof PlateauPacman)) {
            return false;
        }
        Pacman pacman = ((PlateauPacman) partie.getPlateau()).getPacman();
        return pacman != null && pacman.modeSuper();
    }

    public boolean estFantomeActifFrenetique() {
        if (!modePacmanActif || partie == null || partie.getJoueurActif() == null) {
            return false;
        }
        Pion pion = partie.getJoueurActif().getPion();
        return (pion instanceof Fantome) && ((Fantome) pion).getEstFrenetique();
    }

    public int getViesPacman() {
        if (!modePacmanActif || partie == null || !(partie.getPlateau() instanceof PlateauPacman)) {
            return 0;
        }
        return ((PlateauPacman) partie.getPlateau()).getNbViesPacman();
    }

    public int getNbPacGommesMangees() {
        if (!modePacmanActif || partie == null || !(partie.getPlateau() instanceof PlateauPacman)) {
            return 0;
        }
        return ((PlateauPacman) partie.getPlateau()).getNbPacGommesMangees();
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
