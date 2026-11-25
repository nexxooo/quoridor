package model;

import java.util.List;

public class Pacman extends Pion{
    private int vies;

    public Pacman(Coordonnees coordonnees){
        super(coordonnees);
        this.vies = 3;
    }

    public List<Coordonnees> getDeplacementsValides(Plateau plateau){
        return null;
    }

    public boolean mangePacGomme(){
        return false;
    }

    public boolean modeSuper(){
        return false;
    }

    public void perdVie(){
        this.vies--;
    }
}
