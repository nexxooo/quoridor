package model;

import java.util.List;

public class Fantome extends Pion{
    private boolean estFrenetique;
    private boolean estElimine;

    public Fantome(Coordonnees coordonnees){
        super(coordonnees);
        this.estFrenetique = false;
        this.estElimine = false;
    }

    public List<Coordonnees> getDeplacementsValides(Plateau plateau){
        return null;
    }

    public boolean getEstFrenetique(){
        return this.estFrenetique;
    }

    public boolean getEstElimine(){
        return this.estElimine;
    }

    public void setEstFrenetique(boolean frenetique){
        this.estFrenetique = frenetique;
    }

    public void setEstElimine(boolean elimine){
        this.estElimine = elimine;
    }
}
