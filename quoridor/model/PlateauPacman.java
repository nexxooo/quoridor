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
        if (pacGomme != null && estDansGrille(pacGomme.getCoordonnees()))
            listePacGomme.add(pacGomme);
    }

    public boolean aPacGomme(PacGomme pacGomme){
        if (pacGomme == null || pacGomme.getCoordonnees() == null) {
            return false;
        }
        for (PacGomme gomme : listePacGomme) {
            if (gomme != null && !gomme.estMangee() && gomme.estA(pacGomme.getCoordonnees())) {
                return true;
            }
        }
        return false;
    }

    public void collisionPacmanFantome(Pacman p, Fantome f){
        if (p == null || f == null) {
            return;
        }
        // on vérifie si la collision a bien eu lieu (s'ils ont bien les mêmes coordonnées)
        if (p.estA(f.getCoordonnees())){
            // si Pacman est en mode Super, le fantome est elimine
            if (p.modeSuper()) {
                f.setEstElimine(true);
            } else {
                // Sinon, c'est Pacman qui perd une vie
                p.perdVie();
            }
        }
    }

    @Override
    public void traiterArrivee(Pion pion, Coordonnees cible) {
        if (pion == null || cible == null) {
            return;
        }
        for (PacGomme gomme : listePacGomme) {
            if (gomme != null && !gomme.estMangee() && gomme.estA(cible)) {
                gomme.manger();
                pion.surPacGommeMangee(gomme);
                break;
            }
        }
    }

    @Override
    public boolean objectifModeTermine() {
        if (listePacGomme.isEmpty()) {
            return false;
        }
        for (PacGomme gomme : listePacGomme) {
            if (gomme != null && !gomme.estMangee()) {
                return false;
            }
        }
        return true;
    }
}
