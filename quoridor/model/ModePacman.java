package model;

import java.util.List;

public class ModePacman implements ModeStrategy {

    @Override
    public String getNomMode() {
        return "Pacman";
    }

    @Override
    public void initialiserPartie(Plateau plateau) {
        if (plateau != null) {
            plateau.preparerMode();
        }
    }

    @Override
    public Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible) {
        if (plateau == null || pion == null || cible == null || pion.estElimine()) {
            return false;
        }

        List<Coordonnees> valides = pion.getDeplacementsValides(plateau);
        if (valides == null) {
            return false;
        }

        for (Coordonnees c : valides) {
            if (c.getX() == cible.getX() && c.getY() == cible.getY()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin) {
        // En mode Pac-Man, les 6 barrières sont fixes pendant la partie
        return false;
    }

    @Override
    public int calculerPasTour(Plateau plateau, Pion pion) {
        return (pion != null) ? pion.preparerTour(plateau) : 1;
    }

    @Override
    public boolean apresDeplacement(Plateau plateau, Pion pion, List<Joueur> joueurs) {
        if (plateau == null || pion == null) {
            return false;
        }

        boolean pacmanAttrape = plateau.traiterArrivee(pion, pion.getCoordonnees());
        if (pacmanAttrape && !Boolean.TRUE.equals(estFini(plateau, joueurs))) {
            plateau.reinitialiserManche();
            return true;
        }
        return false;
    }

    @Override
    public void finirTour(Plateau plateau, Pion pion) {
        if (pion != null) {
            pion.finDeTour();
        }
    }

    @Override
    public Boolean estFini(Plateau plateau, List<Joueur> joueurs) {
        if (plateau == null || joueurs == null || joueurs.isEmpty()) {
            return false;
        }

        return plateau.objectifModeTermine() || plateau.estPacmanElimine();
    }

    @Override
    public String getNomVainqueur(Plateau plateau, List<Joueur> joueurs, Joueur joueurActif) {
        if (plateau != null && plateau.objectifModeTermine()) {
            return "Pac-Man";
        }
        return "Les Fantômes";
    }
}
