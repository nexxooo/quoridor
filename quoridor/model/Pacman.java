package model;

import java.util.ArrayList;
import java.util.List;

public class Pacman extends Pion {
    private int vies;
    private boolean superMode;
    private boolean superActiveCeTour;

    public Pacman(Coordonnees coordonnees) {
        super(coordonnees);
        this.vies = 3;
        this.superMode = false;
        this.superActiveCeTour = false;
    }

    @Override
    public List<Coordonnees> getDeplacementsValides(Plateau plateau) {
        List<Coordonnees> valides = new ArrayList<>();
        Coordonnees pos = getCoordonnees();
        if (plateau == null || pos == null || estElimine()) {
            return valides;
        }

        int x = pos.getX();
        int y = pos.getY();
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

        for (int[] d : dirs) {
            Coordonnees voisine = new Coordonnees(x + d[0], y + d[1]);
            if (!plateau.estDansGrille(voisine) || plateau.aUnMurEntre(pos, voisine)) {
                continue;
            }
            // En mode Super, Pac-Man peut se déplacer sur un fantôme pour l'éliminer
            if (plateau.estCaseLibre(voisine) || superMode) {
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
        if (plateau.aPacGommeNonMangee(pos)) {
            plateau.traiterArrivee(this, pos);
            return true;
        }
        return false;
    }

    public boolean modeSuper() {
        return superMode;
    }

    public void activerModeSuper(boolean actif) {
        this.superMode = actif;
        if (!actif) {
            this.superActiveCeTour = false;
        }
    }

    @Override
    public int preparerTour(Plateau plateau) {
        return 2;
    }

    @Override
    public void finDeTour() {
        if (superActiveCeTour) {
            superActiveCeTour = false;
        } else {
            superMode = false;
        }
    }

    public void reinitialiserManche(Coordonnees depart) {
        if (depart != null) {
            setCoordonnees(depart.getX(), depart.getY());
        }
        this.superMode = false;
        this.superActiveCeTour = false;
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
            this.superMode = true;
            this.superActiveCeTour = true;
        }
    }

    @Override
    public boolean estElimine() {
        return this.vies <= 0;
    }
}
