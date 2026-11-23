package model;

import java.util.List;

public interface ModeStrategy {
    public String getNomMode();

    public void initialiserPartie(Plateau plateau, List<Joueur> joueurs);

    public Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible);

    public Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin);

    public Boolean estFini(Plateau plateau, List<Joueur> joueurs);
}
