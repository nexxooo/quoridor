package model;

import java.util.List;

public class ModePacman implements ModeStrategy {

    @Override
    public String getNomMode() {
        return "Pacman";
    }

    @Override
    public void initialiserPartie(Plateau plateau){

    }
    @Override
    public Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible) {
        if (plateau == null || pion == null || cible == null) {
            return false;
        }

        List<Coordonnees> valides = pion.getDeplacementsValides(plateau);
        if (valides == null) {
            return false;
        }

        boolean cibleValide = false;
        for (Coordonnees c : valides) {
            if (c.getX() == cible.getX() && c.getY() == cible.getY()) {
                cibleValide = true;
                break;
            }
        }
        if (!cibleValide) {
            return false;
        }

        // Interaction polymorphe avec le plateau et le pion sans exposer les structures internes
        plateau.traiterArrivee(pion, cible);
        return true;
    }

    @Override
    public Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin) {
        // En mode Pac-Man, la pose libre de barrières est désactivée
        return false;
    }

    @Override
    public Boolean estFini(Plateau plateau, List<Joueur> joueurs) {
        if (plateau == null || joueurs == null || joueurs.isEmpty()) {
            return false;
        }

        for (Joueur joueur : joueurs) {
            if (joueur != null && joueur.getPion() != null && joueur.getPion().estElimine()) {
                return true;
            }
        }

        return plateau.objectifModeTermine();
    }

    // Méthode inutilisé pour ModePacman
    @Override
    public void enregistrerPositionsDepart(Plateau plateau){

    }
}