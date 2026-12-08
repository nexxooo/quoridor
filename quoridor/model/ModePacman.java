package model;

import java.util.List;

public class ModePacman implements ModeStrategy{
    public String getNomMode(){
        return "Pacman";
    }

    @Override
    public void initialiserPartie(Plateau plateau) {
    }

    public Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible){
        return null;
    }

    public Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin){
        return null;
    }

    public Boolean estFini(Plateau plateau, List<Joueur> joueurs){
        return null;
    }
}
