package model;

import java.util.ArrayList;
import java.util.List;

public class Joueur {
    protected String nom;
    private Pion pion;
    private List<Mur> listeMurs;
    private int nombreDeplacements;
    private int nombreMursPlaces;

    public Joueur(String nom, Pion pion) {
        this.nom = nom;
        this.pion = pion;
        this.listeMurs = new ArrayList<>();
        this.nombreDeplacements = 0;
        this.nombreMursPlaces = 0;
    }

    public void deplacerPion(Coordonnees coordonnees) {
        if (pion != null && coordonnees != null) {
            pion.seDeplacer(coordonnees);
            nombreDeplacements++;
        }
    }

    public Mur placerMur(Coordonnees debut, Coordonnees fin) {
        if (listeMurs.isEmpty() || debut == null || fin == null) {
            return null;
        }

        // On enlève le mur de la liste du joueur et on lui donne les coordonnées souhaitées
        Mur m = listeMurs.remove(0);
        m.setCoordonnees(debut.getX(), debut.getY());
        m.setCoordonneesFin(fin.getX(), fin.getY());
        nombreMursPlaces++;
        return m;
    }

    public void ajouterMur(int nbMurs){
        if (nbMurs <= 0) {
            return;
        }

        for (int i = 0; i < nbMurs; i++){
            Mur m = new Mur(new Coordonnees(0, 0), new Coordonnees(0, 0));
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

    public int getNombreMursPlaces() {
        return nombreMursPlaces;
    }

    public int getNombreDeplacements() {
        return nombreDeplacements;
    }
}
