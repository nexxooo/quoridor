package controller;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.Coordonnees;
import model.Joueur;
import model.ModeClassique;
import model.Mur;
import model.Partie;
import model.Pion;
import model.Plateau;
import views.Fin;
import views.Jeu;
import views.Menu;
import views.Parametre;

public class Controller {
    private Partie partie;

    private Menu menu;
    private Parametre parametre;
    private Jeu jeu;
    private Fin fin;

    private int derniereTaille;
    private int dernierNbJoueurs;
    private int dernierNbMurs;
    private boolean modePacmanSelectionne;

    public Controller() {
        this.derniereTaille = 9;
        this.dernierNbJoueurs = 2;
        this.dernierNbMurs = 10;
        this.modePacmanSelectionne = false;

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

    public void showParametres(boolean modePacman) {
        this.modePacmanSelectionne = modePacman;
        parametre.setModePacman(modePacman);
        nettoyerVueJeu();
        menu.setVisible(false);
        fin.setVisible(false);
        parametre.setVisible(true);
    }

    public void initPartie(int taille, int nbJoueurs, int nbMurs, boolean modePacman) {
        this.modePacmanSelectionne = modePacman;

        if (modePacman) {
            JOptionPane.showMessageDialog(
                    parametre.isVisible() ? parametre : menu,
                    "Le mode Pac-Man n'est pas encore implémenté dans le modèle.",
                    "Mode Pac-Man",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        this.derniereTaille = (taille == 11) ? 11 : 9;
        this.dernierNbJoueurs = (nbJoueurs == 4) ? 4 : 2;
        this.dernierNbMurs = (this.dernierNbJoueurs == 4) ? 5 : nbMurs;

        nettoyerVueJeu();

        Plateau plateau = new Plateau(this.derniereTaille);
        List<Joueur> joueurs = creerJoueursClassique(this.derniereTaille, this.dernierNbJoueurs, this.dernierNbMurs);
        for (Joueur joueur : joueurs) {
            plateau.ajouterPion(joueur.getPion());
        }

        ModeClassique strategy = new ModeClassique();
        strategy.enregistrerPositionsDepart(plateau);

        this.partie = new Partie(plateau, joueurs, strategy);

        this.jeu = new Jeu(this, this.derniereTaille);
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
        if (partie == null || debut == null || fin == null || partie.isPartieFinie()) {
            return;
        }

        boolean place = partie.placerMur(debut, fin);
        if (place && partie.isPartieFinie()) {
            showFin();
        }
    }

    public void showFin() {
        String nomVainqueur = "";
        if (partie != null && partie.getVainqueur() != null) {
            nomVainqueur = partie.getVainqueur().getNom();
        }
        fin.setVainqueur(nomVainqueur);
        fin.masquerScoresPacman();

        if (jeu != null) {
            jeu.setVisible(false);
        }
        menu.setVisible(false);
        parametre.setVisible(false);
        fin.setVisible(true);
    }

    public void rejouer() {
        initPartie(derniereTaille, dernierNbJoueurs, dernierNbMurs, modePacmanSelectionne);
    }

    public List<Coordonnees> getPositionsPions() {
        List<Coordonnees> positions = new ArrayList<>();
        if (partie == null || partie.getJoueurs() == null) {
            return positions;
        }
        for (Joueur joueur : partie.getJoueurs()) {
            if (joueur != null && joueur.getPion() != null && joueur.getPion().getCoordonnees() != null) {
                positions.add(joueur.getPion().getCoordonnees());
            }
        }
        return positions;
    }

    public Coordonnees getPositionPionActif() {
        if (partie == null || partie.isPartieFinie()) {
            return null;
        }
        Joueur actif = partie.getJoueurActif();
        if (actif == null || actif.getPion() == null) {
            return null;
        }
        return actif.getPion().getCoordonnees();
    }

    public List<Coordonnees> getDeplacementsValides() {
        if (partie == null || partie.getPlateau() == null || partie.isPartieFinie()) {
            return new ArrayList<>();
        }
        Joueur actif = partie.getJoueurActif();
        if (actif == null || actif.getPion() == null) {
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
