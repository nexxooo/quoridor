package model;

import java.util.ArrayList;
import java.util.List;

public class Fantome extends Pion {
    private boolean estFrenetique;
    private boolean estElimine;

    public Fantome(Coordonnees coordonnees) {
        super(coordonnees);
        this.estFrenetique = false;
        this.estElimine = false;
    }

    @Override
    public List<Coordonnees> getDeplacementsValides(Plateau plateau) {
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
            if (!plateau.estDansGrille(voisine) || plateau.aUnMurEntre(pos, voisine)) {
                continue;
            }
            // Les fantômes ne peuvent pas stationner sur une Super Pac-gomme non mangée
            if (plateau.estCaseInterditeFantome(voisine)) {
                continue;
            }
            // Case libre ou occupée par Pac-Man (mais pas par un autre fantôme)
            if (plateau.estCaseLibre(voisine) || plateau.contientPacman(voisine)) {
                valides.add(voisine);
            }
        }

        return valides;
    }

    public boolean aPacmanEnLigneDeMire(Plateau plateau, Coordonnees posPacman) {
        Coordonnees pos = getCoordonnees();
        if (plateau == null || pos == null || posPacman == null || estElimine) {
            return false;
        }

        int fx = pos.getX();
        int fy = pos.getY();
        int px = posPacman.getX();
        int py = posPacman.getY();

        if (fx == px && fy != py) {
            int yMin = Math.min(fy, py);
            int yMax = Math.max(fy, py);
            for (int y = yMin; y < yMax; y++) {
                if (plateau.aUnMurEntre(new Coordonnees(fx, y), new Coordonnees(fx, y + 1))) {
                    return false;
                }
            }
            return true;
        }

        if (fy == py && fx != px) {
            int xMin = Math.min(fx, px);
            int xMax = Math.max(fx, px);
            for (int x = xMin; x < xMax; x++) {
                if (plateau.aUnMurEntre(new Coordonnees(x, fy), new Coordonnees(x + 1, fy))) {
                    return false;
                }
            }
            return true;
        }

        return false;
    }

    @Override
    public int preparerTour(Plateau plateau) {
        Coordonnees posPacman = (plateau != null) ? plateau.getPositionPacman() : null;
        this.estFrenetique = aPacmanEnLigneDeMire(plateau, posPacman);
        return this.estFrenetique ? 2 : 1;
    }

    @Override
    public void finDeTour() {
        this.estFrenetique = false;
    }

    public void reinitialiserManche(Coordonnees depart) {
        if (depart != null) {
            setCoordonnees(depart.getX(), depart.getY());
        }
        this.estElimine = false;
        this.estFrenetique = false;
    }

    public boolean getEstFrenetique() {
        return this.estFrenetique;
    }

    @Override
    public boolean estFrenetique() {
        return this.estFrenetique;
    }

    public boolean getEstElimine() {
        return this.estElimine;
    }

    @Override
    public boolean estElimine() {
        return this.estElimine;
    }

    public void setEstFrenetique(boolean frenetique) {
        this.estFrenetique = frenetique;
    }

    public void setEstElimine(boolean elimine) {
        this.estElimine = elimine;
    }
}
