package model;

import java.util.ArrayList;
import java.util.List;

public class Joueur {
    protected String nom;
    private Pion pion;
    private List<Mur> listeMurs;
    private int nombreDeplacements;

    public Joueur(String nom, Pion pion) {
        this.nom = nom;
        this.pion = pion;
        this.listeMurs = new ArrayList<>();
        this.nombreDeplacements = 0;
    }

    public void deplacerPion(Coordonnees coordonnees) {
        if (pion != null && coordonnees != null) {
            pion.seDeplacer(coordonnees);
            nombreDeplacements++;
        }
    }

    public void placerMur(Coordonnees debut, Coordonnees fin) {
        if (listeMurs.isEmpty() || debut == null || fin == null) {
            return;
        }

        // On enlève le mur de la liste du joueur et on lui donne les coordonnées souhaitées
        Mur m = listeMurs.removeFirst();
        m.setCoordonnees(debut.getX(), debut.getY());
        m.setCoordonneesFin(fin.getX(), fin.getY());

    }

    public void ajouterMur(int nbMurs){
        if (nbMurs <= 0) {
            return;
        }

        // On met des coordonnées nulles en attendant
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
        return listeMurs.size();
    }

    public int getNombreDeplacements() {
        return nombreDeplacements;
    }
}
