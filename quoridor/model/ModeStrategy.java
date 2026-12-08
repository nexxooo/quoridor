package model;

import java.util.List;

public interface ModeStrategy {
    public abstract String getNomMode();

    public abstract void initialiserPartie(Plateau plateau);

    public abstract Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible);

    public abstract Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin);

    public abstract void enregistrerPositionsDepart(Plateau plateau);

    public abstract Boolean estFini(Plateau plateau, List<Joueur> joueurs);
}
