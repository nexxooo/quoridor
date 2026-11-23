package model;

import java.util.List;

public class Partie {
    private Plateau plateau;
    private List<Joueur> joueurs;
    private ModeStrategy strategy;

    public Partie(Plateau plateau, List<Joueur> joueurs, ModeStrategy strategy) {
    }

    public boolean deplacerPion(Coordonnees cible) {
        return false;
    }

    public boolean placerMur(Coordonnees debut, Coordonnees fin) {
        return false;
    }

    public boolean estFini() {
        return false;
    }

    public void finPartie() {
    }

    public void switchStrategy(ModeStrategy strategy) {
    }

    public Joueur getJoueurActif() {
        return null;
    }

    public Plateau getPlateau() {
        return null;
    }

    public List<Joueur> getJoueurs() {
        return null;
    }

}
