package model;

import java.util.ArrayList;
import java.util.List;

public class ModeClassique implements ModeStrategy {
    public String getNomMode(){
        return "Classique";
    }

    public Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible){
        return null;
    }

    public Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin){
        return null;
    }

    public Boolean estFini(Plateau plateau, List<Joueur> joueurs){
        if (plateau == null || joueurs == null || joueurs.isEmpty()) {
            return false;
        }

        int taille = plateau.getTaille();

        for (Joueur joueur : joueurs) {
            if (joueur == null || joueur.getPion() == null || joueur.getPion().getCoordonnees() == null) {
                continue;
            }

            Coordonnees pos = joueur.getPion().getCoordonnees();
            /*
            if (aAtteintLigneArrivee(depart, pos, taille)) {
                return true;
            }
            */

        }

        return false;
    }

    private boolean aAtteintLigneArrivee(Coordonnees depart, Coordonnees actuelle, int taille) {
        if (depart == null || actuelle == null) {
            return false;
        }

        int milieu = taille / 2;

        // Départ au milieu de la ligne du haut ou du bas
        if (depart.getX() == milieu) {
            if (depart.getY() == 0) {
                return actuelle.getY() == taille - 1;
            }
            if (depart.getY() == taille - 1) {
                return actuelle.getY() == 0;
            }
        }

        // Départ au milieu de la colonne de gauche ou de droite (utile à 4 joueurs ou plateau tourné)
        if (depart.getY() == milieu) {
            if (depart.getX() == 0) {
                return actuelle.getX() == taille - 1;
            }
            if (depart.getX() == taille - 1) {
                return actuelle.getX() == 0;
            }
        }

        return false;
    }
}
