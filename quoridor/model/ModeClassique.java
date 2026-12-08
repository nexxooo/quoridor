package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModeClassique implements ModeStrategy {
    public String getNomMode(){
        return "Classique";
    }

    private final Map<Pion, Coordonnees> positionsDepart = new HashMap<>();

    /*
    A appeler quand les pions sont placés, mais avant le premier tour
     */
    @Override
    public void enregistrerPositionsDepart(Plateau plateau){
        positionsDepart.clear();
        if (plateau == null || plateau.getListePions() == null) {
            return;
        }
        for (Pion pion : plateau.getListePions()) {
            if (pion != null && pion.getCoordonnees() != null) {
                Coordonnees c = pion.getCoordonnees();
                positionsDepart.put(pion, new Coordonnees(c.getX(), c.getY()));
            }
        }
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

            Pion pion = joueur.getPion();
            Coordonnees depart = positionsDepart.get(pion);
            Coordonnees actuelle = pion.getCoordonnees();

            if (aAtteintLigneArrivee(depart, actuelle, taille)) {
                return true;
            }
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

    public Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible){
        if (plateau == null || pion == null || cible == null) {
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

    public Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin){
        return null;
    }
}
