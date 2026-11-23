package model;

import java.util.List;

public abstract class Joueur {
    protected String nom;
    private Pion pion;
    private List<Mur> listeMurs;

    public Joueur(String nom, Pion pion) {
        this.nom = nom;
        this.pion = pion;
    }

    public void deplacerPion(Coordonnees coordonnees) {
    }

    public void placerMur(Coordonnees debut, Coordonnees fin) {
    }

    public String getNom() {
        return null;
    }

    public Pion getPion() {
        return null;
    }

    public List<Mur> getListeMurs() {
        return listeMurs;
    }

    public int getNombreMursRestants() {
        return 0;
    }

    public int getNombreDeplacements() {
        return 0;
    }
}
