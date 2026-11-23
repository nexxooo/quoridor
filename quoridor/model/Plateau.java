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
    }

    public void reinitialiser() {
    }

    public void updatePlateau() {
    }

    public boolean estDansGrille(Coordonnees c) {
        return false;
    }

    public boolean estCaseLibre(Coordonnees c) {
        return false;
    }

    public boolean aUnMurEntre(Coordonnees c1, Coordonnees c2) {
        return false;
    }

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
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

}
