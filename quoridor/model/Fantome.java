package model;

import java.util.ArrayList;
import java.util.List;

public class Fantome extends Pion{
    private boolean estFrenetique;
    private boolean estElimine;

    public Fantome(Coordonnees coordonnees){
        super(coordonnees);
        this.estFrenetique = false;
        this.estElimine = false;
    }

    @Override
    public List<Coordonnees> getDeplacementsValides(Plateau plateau){
        List<Coordonnees> valides = new ArrayList<>();
        Coordonnees pos = getCoordonnees();
        if (plateau == null || pos == null || estElimine) {
            return valides;
        }

        int x = pos.getX();
        int y = pos.getY();
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

        for (int[] d : dirs) {
            Coordonnees voisine = new Coordonnees(x + d[0], y + d[1]);
            if (plateau.estDansGrille(voisine)
                    && !plateau.aUnMurEntre(pos, voisine)
                    && plateau.estCaseLibre(voisine)) {
                valides.add(voisine);
            }
        }

        return valides;
    }

    public boolean getEstFrenetique(){
        return this.estFrenetique;
    }

    public boolean getEstElimine(){
        return this.estElimine;
    }

    public void setEstFrenetique(boolean frenetique){
        this.estFrenetique = frenetique;
    }

    public void setEstElimine(boolean elimine){
        this.estElimine = elimine;
    }
}
