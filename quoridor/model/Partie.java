package model;

import java.util.List;

public class Partie {
    private Plateau plateau;
    private List<Joueur> joueurs;
    private ModeStrategy strategy;
    private int indexJoueurActif;
    private boolean partieFinie;

    // Constructeur
    public Partie(Plateau plateau, List<Joueur> joueurs, ModeStrategy strategy) {
        this.plateau = plateau;
        this.joueurs = joueurs;
        this.strategy = strategy;
        this.indexJoueurActif = 0;
        this.partieFinie = false;
    }

    public boolean deplacerPion(Coordonnees cible) {
        Joueur joueurActif = getJoueurActif();
        if (partieFinie || strategy == null || joueurActif == null || joueurActif.getPion() == null) {
            return false;
        }

        boolean valide = strategy.deplacerPion(plateau, joueurActif.getPion(), cible);
        if (valide){
            joueurActif.deplacerPion(cible);
            if (estFini()){
                setPartieFinie();
            }
            else{
                passerAuJoueurSuivant();
            }
            return true;
        }
        return false;
    }

    public void passerAuJoueurSuivant() {
        if (joueurs != null && !joueurs.isEmpty()) {
            indexJoueurActif = indexJoueurActif + 1;
        }
    }

    public boolean placerMur(Coordonnees debut, Coordonnees fin) {
        Joueur joueurActif = getJoueurActif();
        if (partieFinie || strategy == null || joueurActif == null || joueurActif.getNombreMursRestants() <= 0) {
            return false;
        }

        Boolean valide = strategy.placerMur(plateau, joueurActif.getPion(), debut, fin);
        if (Boolean.TRUE.equals(valide)) {
            joueurActif.placerMur(debut, fin);
            if (estFini()) {
                setPartieFinie();
            } else {
                passerAuJoueurSuivant();
            }
            return true;
        }
        return false;
    }

    public boolean estFini() {
        if (strategy == null) {
            return false;
        }
        // les conditions de fins sont différentes en fonction du mode
        return strategy.estFini(plateau, joueurs);
    }

    public void setPartieFinie(){
        partieFinie = true;
    }

    public void switchStrategy(ModeStrategy strategy) {
        this.strategy = strategy;
    }

    public Joueur getJoueurActif() {
        if (joueurs == null || joueurs.isEmpty()) {
            return null;
        }
        return joueurs.get(indexJoueurActif);
    }

    public Plateau getPlateau() {
        return plateau;
    }

    public List<Joueur> getJoueurs() {
        return joueurs;
    }

}
