package model;

public class Mur extends Entite{
    private Coordonnees coordonneesFin;

    public Mur(Coordonnees debut, Coordonnees fin) {
        super(debut);
        this.coordonneesFin = fin;
    }

    public Coordonnees getCoordonneesFin() {
        return coordonneesFin;
    }

    public boolean bloquePassage(Coordonnees c1, Coordonnees c2) {
        return false;
    }
}
