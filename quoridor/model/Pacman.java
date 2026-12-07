package model;

import java.util.ArrayList;
import java.util.List;

public class Pacman extends Pion {
    private int vies;
    private boolean superMode;

    public Pacman(Coordonnees coordonnees) {
        super(coordonnees);
        this.vies = 3;
        this.superMode = false;
    }

    @Override
    public List<Coordonnees> getDeplacementsValides(Plateau plateau) {
        List<Coordonnees> valides = new ArrayList<>();
        Coordonnees pos = getCoordonnees();
        if (plateau == null || pos == null) {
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

    public boolean mangePacGomme(PlateauPacman plateau) {
        Coordonnees pos = getCoordonnees();
        if (plateau == null || pos == null) {
            return false;
        }
        PacGomme gomme = new PacGomme(pos);
        if (plateau.aPacGomme(gomme)) {
            gomme.manger();
            return true;
        }
        return false;
    }

    public boolean modeSuper() {
        return superMode;
    }

    public void activerModeSuper(boolean actif) {
        this.superMode = actif;
    }

    public void perdVie() {
        this.vies--;
        if (this.vies < 0) {
            this.vies = 0;
        }
    }

    public int getVies() {
        return vies;
    }

    @Override
    public void surPacGommeMangee(PacGomme gomme) {
        if (gomme != null) {
            activerModeSuper(true);
        }
    }

    @Override
    public boolean estElimine() {
        return this.vies <= 0;
    }
}