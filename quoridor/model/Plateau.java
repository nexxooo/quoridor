package model;

import java.util.ArrayList;
import java.util.List;

public class Plateau {
    private int taille;
    private List<Pion> listePions;
    private List<Mur> listeMurs;
    private List<Observer> observers;

    public Plateau(int taille) {
        this.taille = taille;
        this.observers = new ArrayList<>();
        this.listePions = new ArrayList<>();
        this.listeMurs = new ArrayList<>();
    }

    // on vide le plateau de tous ses murs et ses pions
    public void reinitialiser() {
        listePions.clear();
        listeMurs.clear();
        notifyObserversPions();
        notifyObserversMurs();
    }

    public void viderMurs() {
        listeMurs.clear();
        notifyObserversMurs();
    }

    // Avant d'ajouter l'élément, vérifie qu'il soit bien dans la grille
    public void ajouterPion(Pion pion) {
        if (pion != null && estDansGrille(pion.getCoordonnees())) {
            listePions.add(pion);
            notifyObserversPions();
        }
    }

    // Avant d'ajouter l'élément, vérifie qu'il soit bien dans la grille
    public void ajouterMur(Mur mur) {
        if (mur != null && estBorneMurValide(mur.getCoordonnees()) && estBorneMurValide(mur.getCoordonneesFin())) {
            listeMurs.add(mur);
            notifyObserversMurs();
        }
    }

    // indique par true ou false si les coordonnees sont bien présentes dans la grille
    public boolean estDansGrille(Coordonnees c) {
        return c != null && c.getX() >= 0 && c.getX() < taille && c.getY() >= 0 && c.getY() < taille;
    }

    // indique si une extrémité de mur est dans les bornes [0, taille]
    public boolean estBorneMurValide(Coordonnees c) {
        return c != null && c.getX() >= 0 && c.getX() <= taille && c.getY() >= 0 && c.getY() <= taille;
    }

    public boolean estCaseLibre(Coordonnees c) {
        // Parcours de la liste des pions actifs (non éliminés)
        for (Pion pion : listePions) {
            if (pion != null && !pion.estElimine() && pion.estA(c)) {
                return false;
            }
        }
        return true;
    }

    public boolean estCaseInterditeFantome(Coordonnees c) {
        return false;
    }

    public boolean contientPacman(Coordonnees c) {
        return false;
    }

    public boolean aUnMurEntre(Coordonnees c1, Coordonnees c2) {
        if (c1 == null || c2 == null)
            return false;

        for (Mur mur : listeMurs) {
            if (mur.bloquePassage(c1, c2))
                return true;
        }
        return false;
    }

    public void addObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    public void notifyObserversMurs() {
        for (Observer obs : new ArrayList<>(observers)) {
            obs.updateMurs();
        }
    }

    public void notifyObserversPions() {
        for (Observer obs : new ArrayList<>(observers)) {
            obs.updatePions();
        }
    }

    public int getTaille() {
        return taille;
    }

    public List<Pion> getListePions() {
        return listePions;
    }

    public List<Mur> getListeMurs() {
        return listeMurs;
    }

    // Retourne true si une réinitialisation de manche doit être déclenchée
    public boolean traiterArrivee(Pion pion, Coordonnees cible) {
        return false;
    }

    public boolean objectifModeTermine() {
        return false;
    }

    public List<Coordonnees> getPositionsPacGommesRestantes() {
        return new ArrayList<>();
    }

    public boolean estPacmanEnModeSuper() {
        return false;
    }

    public int getNbViesPacman() {
        return 0;
    }

    public int getNbPacGommesMangees() {
        return 0;
    }

    public int getScoreFantomes() {
        return 0;
    }

    public void preparerMode() {
    }

    public void reinitialiserManche() {
    }

    public Coordonnees getPositionPacman() {
        return null;
    }

    public boolean estPacmanElimine() {
        return false;
    }
}
