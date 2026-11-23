package model;

public abstract class Entite {
    private Coordonnees coordonnees;

    public Entite(Coordonnees coordonnees) {
        this.coordonnees = coordonnees;
    }

    public Coordonnees getCoordonnees() {
        return coordonnees;
    }

    // Remplace les coordonnées de x et y par celles choisies (utilise les méthodes get et set de Coordonnees)
    public void setCoordonnees(int x, int y) {
        coordonnees.setX(x);
        coordonnees.setY(y);
    }

    public boolean estA(Coordonnees c) {
        return false;
    }
}
