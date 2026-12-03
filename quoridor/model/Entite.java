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

    // Compare les coordonnées X et Y de l'entite avec celles entrées en paramètre
    public boolean estA(Coordonnees c) {
        if (coordonnees == null || c == null) {
            return false;
        }
        return coordonnees.getX() == c.getX() && coordonnees.getY() == c.getY();
    }
}
