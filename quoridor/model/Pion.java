package model;

import java.util.List;

public class Pion extends Entite{
    public Pion(Coordonnees coordonnees) {
        super(coordonnees);
    }

    public void seDeplacer(Coordonnees cible) {
        if (cible != null)
            setCoordonnees(cible.getX(), cible.getY());
    }

    public List<Coordonnees> getDeplacementsValides(Plateau plateau) {

        return null;
    }
}
