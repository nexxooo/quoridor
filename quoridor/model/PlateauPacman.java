package model;

import java.util.ArrayList;
import java.util.List;

public class PlateauPacman extends Plateau{
    private List<PacGomme> listePacGomme;

    public PlateauPacman(int taille){
        super(taille);
        this.listePacGomme = new ArrayList<>();
    }

    // Avant d'ajouter l'élément, vérifie qu'il soit bien dans la grille
    public void ajouterPacGomme(PacGomme pacGomme){
        if (estDansGrille(pacGomme.getCoordonnees()))
            listePacGomme.add(pacGomme);
    }

    public boolean aPacGomme(PacGomme pacGomme){
        return estDansGrille(pacGomme.getCoordonnees());
    }

    public void collisionPacmanFantome(Pacman p, Fantome f){
        // on vérifie si la collision a bien eu lieu (s'ils ont bien les mêmes coordonnées)
        if (p.estA(f.getCoordonnees())){
            // si Pacman est en mode Super, le fantome est elimine
            if (p.modeSuper())
                f.setEstElimine(true);
            // Sinon, c'est Pacman qui perd une vie
            p.perdVie();
        }
    }
}
