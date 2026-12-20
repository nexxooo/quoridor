package model;

import java.util.ArrayList;
import java.util.List;

public class Pion extends Entite {
    private final Coordonnees positionDepart;

    public Pion(Coordonnees coordonnees) {
        super(coordonnees);
        this.positionDepart = (coordonnees != null)
                ? new Coordonnees(coordonnees.getX(), coordonnees.getY())
                : null;
    }

    public Coordonnees getPositionDepart() {
        return positionDepart;
    }

    public void seDeplacer(Coordonnees cible) {
        if (cible != null)
            setCoordonnees(cible.getX(), cible.getY());
    }

    public List<Coordonnees> getDeplacementsValides(Plateau plateau) {
        List<Coordonnees> valides = new ArrayList<>();
        if (plateau == null || getCoordonnees() == null) {
            return valides;
        }

        int x = getCoordonnees().getX();
        int y = getCoordonnees().getY();
        int[][] directions = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

        for (int[] d : directions) {
            Coordonnees voisine = new Coordonnees(x + d[0], y + d[1]);
            if (!plateau.estDansGrille(voisine)) {
                continue;
            }
            if (plateau.aUnMurEntre(getCoordonnees(), voisine)) {
                continue;
            }
            if (plateau.estCaseLibre(voisine)) {
                valides.add(voisine);
            } else {
                // Face-à-face : tentative de saut tout droit derrière le pion adverse
                Coordonnees derriere = new Coordonnees(x + 2 * d[0], y + 2 * d[1]);
                if (plateau.estDansGrille(derriere)
                        && !plateau.aUnMurEntre(voisine, derriere)
                        && plateau.estCaseLibre(derriere)) {
                    valides.add(derriere);
                } else {
                    // Bifurcations latérales si le saut droit est bloqué
                    int[][] laterales = (d[0] != 0)
                            ? new int[][] { { 0, 1 }, { 0, -1 } }
                            : new int[][] { { 1, 0 }, { -1, 0 } };
                    for (int[] lat : laterales) {
                        Coordonnees cote = new Coordonnees(voisine.getX() + lat[0], voisine.getY() + lat[1]);
                        if (plateau.estDansGrille(cote)
                                && !plateau.aUnMurEntre(voisine, cote)
                                && plateau.estCaseLibre(cote)) {
                            valides.add(cote);
                        }
                    }
                }
            }
        }
        return valides;
    }

    // Par défaut sans effet pour un pion générique
    public void surPacGommeMangee(PacGomme gomme) {
    }

    // Par défaut un pion générique n'est pas éliminé
    public boolean estElimine() {
        return false;
    }

    // Par défaut un pion générique n'est pas en mode frénétique
    public boolean estFrenetique() {
        return false;
    }

    // Par défaut un pion dispose d'1 pas par tour
    public int preparerTour(Plateau plateau) {
        return 1;
    }

    // Par défaut rien à nettoyer en fin de tour
    public void finDeTour() {
    }
}
