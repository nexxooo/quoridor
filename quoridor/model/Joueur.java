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

    // EN COURS : VOIR COMMENT ON FAIT POUR STOCKER ET PLACER UN MUR
    public void ajouterMur(int nbMurs){
        Coordonnees nulles = new Coordonnees(0, 0);

        for (int i = 0; i < nbMurs; i++){
            Mur m = new Mur(nulles, nulles);
            listeMurs.add(m);
        }
    }

    public String getNom() {
        return nom;
    }

    public Pion getPion() {
        return pion;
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
