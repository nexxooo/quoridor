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
    }

    // Avant d'ajouter l'élément, vérifie qu'il soit bien dans la grille
    public void ajouterPion(Pion pion){
        if (estDansGrille(pion.getCoordonnees()))
            listePions.add(pion);
    }

    // Avant d'ajouter l'élément, vérifie qu'il soit bien dans la grille
    public void ajouterMur(Mur mur){
        if (estDansGrille(mur.getCoordonnees()) && estDansGrille(mur.getCoordonneesFin()))
            listeMurs.add(mur);
    }

    // indique par true ou false si les coordonnees sont bien présentes dans la grille
    public boolean estDansGrille(Coordonnees c) {
        return c.getX() <= taille && c.getY() <= taille;
    }

    public boolean estCaseLibre(Coordonnees c) {
        // Parcours de la liste des pions
        for (Pion pion : listePions){
            // Si un des éléments de la liste est sur la même case que la coordonnée entrée en paramètre, la case est occupée (renvoie false)
            if (pion.estA(c)){
                return false;
            }
        }
        // Sinon tout va bien, donc on renvoie true
        return true;
    }


    public boolean aUnMurEntre(Coordonnees c1, Coordonnees c2) {
        if (c1 == null || c2 == null)
            return false;

        for (Mur mur : listeMurs){
            if (mur.bloquePassage(c1, c2))
                return true;
        }
        return false;
    }

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    private void notifyObserversMurs() {
        for (Observer obs : observers){
            obs.updateMurs();
        }
    }

    private void notifyObserversPions() {
        for (Observer obs : observers){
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

    public void traiterArrivee(Pion pion, Coordonnees cible) {
        // Rien par défaut sur un plateau classique
    }

    public boolean objectifModeTermine() {
        return false;
    }

}
