package model;

import java.util.List;

public class PlateauPacman extends Plateau{
    private List<PacGomme> listePacGomme;

    public PlateauPacman(int taille){
        super(taille);
    }

    public boolean aPacGomme(Coordonnees c){
        return false;
    }

    public void collisionPacmanFantome(){

    }
}
