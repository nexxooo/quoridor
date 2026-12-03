package model;

public class Coordonnees {
    private int x;
    private int y;

    public Coordonnees(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }


    // Multiplie les coordonnees de l'objet Coordonnees par un facteur et renvoie la classe ainsi modifiée
    public Coordonnees multiplie(int facteur) {
        this.setX(this.getX() * facteur);
        this.setY(this.getY() * facteur);
        return this;
    }

    public Coordonnees additionne(Coordonnees terme) {
        this.setX(this.getX() + terme.getX());
        this.setY(this.getY() + terme.getY());
        return this;
    }


}
