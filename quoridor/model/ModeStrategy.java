package model;

import java.util.List;

public interface ModeStrategy {
    public abstract String getNomMode();

    public abstract void initialiserPartie(Plateau plateau);

    public abstract Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible);

    public abstract Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin);

    public abstract Boolean estFini(Plateau plateau, List<Joueur> joueurs);

    public abstract int calculerPasTour(Plateau plateau, Pion pion);

    public abstract boolean apresDeplacement(Plateau plateau, Pion pion, List<Joueur> joueurs);

    public abstract void finirTour(Plateau plateau, Pion pion);

    public abstract String getNomVainqueur(Plateau plateau, List<Joueur> joueurs, Joueur joueurActif);
}
