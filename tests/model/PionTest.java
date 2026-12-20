package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class PionTest {

    @Test
    void testSeDeplacer() {
        Pion pion = new Pion(new Coordonnees(4, 4));
        pion.seDeplacer(new Coordonnees(4, 3));
        assertEquals(4, pion.getCoordonnees().getX());
        assertEquals(3, pion.getCoordonnees().getY());

        pion.seDeplacer(null);
        assertEquals(4, pion.getCoordonnees().getX());
        assertEquals(3, pion.getCoordonnees().getY());
    }

    @Test
    void testGetDeplacementsValidesCasesLibresEtMurs() {
        Plateau plateau = new Plateau(9);
        Pion pion = new Pion(new Coordonnees(4, 4));
        plateau.ajouterPion(pion);

        List<Coordonnees> valides = pion.getDeplacementsValides(plateau);
        assertEquals(4, valides.size());
        assertTrue(contient(valides, 5, 4));
        assertTrue(contient(valides, 3, 4));
        assertTrue(contient(valides, 4, 5));
        assertTrue(contient(valides, 4, 3));

        // Mur au-dessus de (4,4)
        plateau.ajouterMur(new Mur(new Coordonnees(4, 4), new Coordonnees(6, 4)));
        List<Coordonnees> apresMur = pion.getDeplacementsValides(plateau);
        assertEquals(3, apresMur.size());
        assertFalse(contient(apresMur, 4, 3));

        assertTrue(pion.getDeplacementsValides(null).isEmpty());
    }

    @Test
    void testGetDeplacementsValidesSautEtBifurcation() {
        Plateau plateau = new Plateau(9);
        Pion p1 = new Pion(new Coordonnees(4, 4));
        Pion p2 = new Pion(new Coordonnees(4, 3));
        plateau.ajouterPion(p1);
        plateau.ajouterPion(p2);

        // Saut droit par-dessus p2
        List<Coordonnees> saut = p1.getDeplacementsValides(plateau);
        assertTrue(contient(saut, 4, 2));
        assertFalse(contient(saut, 4, 3));

        // Mur derrière p2 -> bifurcation gauche et droite
        plateau.ajouterMur(new Mur(new Coordonnees(3, 3), new Coordonnees(5, 3)));
        List<Coordonnees> bifurcation = p1.getDeplacementsValides(plateau);
        assertFalse(contient(bifurcation, 4, 2));
        assertTrue(contient(bifurcation, 3, 3));
        assertTrue(contient(bifurcation, 5, 3));
    }

    @Test
    void testSurPacGommeMangee() {
        Pion pion = new Pion(new Coordonnees(1, 1));
        assertDoesNotThrow(() -> pion.surPacGommeMangee(new PacGomme(new Coordonnees(1, 1))));
    }

    @Test
    void testGetPositionDepartEtEstFrenetique() {
        Pion pion = new Pion(new Coordonnees(4, 8));
        pion.seDeplacer(new Coordonnees(4, 7));

        // La position de départ reste inchangée après un déplacement
        assertEquals(4, pion.getPositionDepart().getX());
        assertEquals(8, pion.getPositionDepart().getY());
        assertFalse(pion.estFrenetique());
        assertEquals(1, pion.preparerTour(new Plateau(9)));
        assertDoesNotThrow(() -> pion.finDeTour());
    }

    @Test
    void testEstElimine() {
        Pion pion = new Pion(new Coordonnees(4, 4));
        assertFalse(pion.estElimine());
    }

    private boolean contient(List<Coordonnees> coords, int x, int y) {
        for (Coordonnees c : coords) {
            if (c.getX() == x && c.getY() == y) {
                return true;
            }
        }
        return false;
    }
}
