package model;

import java.util.ArrayList;
import java.util.List;

public class PlateauPacman extends Plateau{
    private List<PacGomme> listePacGommes;

    public PlateauPacman(int taille){
        super(taille);
        this.listePacGommes = new ArrayList<>();
    }

    // Avant d'ajouter l'élément, vérifie qu'il soit bien dans la grille
    public void ajouterPacGomme(PacGomme pacGomme){
        if (estDansGrille(pacGomme.getCoordonnees()))
            listePacGommes.add(pacGomme);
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

    @Override
    public void traiterArrivee(Pion pion, Coordonnees cible) {
        if (pion == null || cible == null) {
            return;
        }
        for (PacGomme gomme : listePacGommes) {
            if (!gomme.estMangee() && gomme.estA(cible)) {
                gomme.manger();
                pion.surPacGommeMangee(gomme);
                break;
            }
        }
    }

    @Override
    public boolean objectifModeTermine() {
        if (listePacGommes.isEmpty()) {
            return false;
        }
        for (PacGomme gomme : listePacGommes) {
            if (!gomme.estMangee()) {
                return false;
            }
        }
        return true;
    }
}
