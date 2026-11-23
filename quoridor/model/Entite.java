package model;

public abstract class Entite {
    protected Coordonnees coordonnees;

    public Entite(Coordonnees coordonnees) {
    }

    public Coordonnees getCoordonnees() {
        return null;
    }

    public void setCoordonnees(int x, int y) {
    }

    public boolean estA(Coordonnees c) {
        return false;
    }
}
