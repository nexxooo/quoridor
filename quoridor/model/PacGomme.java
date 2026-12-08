package model;

public class PacGomme extends Entite{
    private boolean estMangee;

    public PacGomme(Coordonnees coordonnees){
        super(coordonnees);
        this.estMangee = false;
    }

    public boolean estMangee(){
        return estMangee;
    }

    public void manger(){
        this.estMangee = true;
    }
}
