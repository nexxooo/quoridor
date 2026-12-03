package model;

import java.util.List;

public class Partie {
    private Plateau plateau;
    private List<Joueur> joueurs;
    private ModeStrategy strategy;

    // Constructeur
    public Partie(Plateau plateau, List<Joueur> joueurs, ModeStrategy strategy) {
        this.plateau = plateau;
        this.joueurs = joueurs;
        this.strategy = strategy;
    }

    public boolean deplacerPion(Coordonnees cible) {
        return false;
    }

    public boolean placerMur(Coordonnees debut, Coordonnees fin) {
        return false;
    }

    public boolean estFini() {
        // les conditions de fins sont différentes en fonction du mode
        return strategy.estFini(plateau, joueurs);
    }

    public void finPartie() {
    }

    public void switchStrategy(ModeStrategy strategy) {
        this.strategy = strategy;
    }

    public Joueur getJoueurActif() {
        return null;
    }

    public Plateau getPlateau() {
        return plateau;
    }

    public List<Joueur> getJoueurs() {
        return joueurs;
    }

}
