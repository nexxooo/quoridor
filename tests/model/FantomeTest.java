package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class FantomeTest {

    @Test
    void testGetEtSetEstFrenetique() {
        Fantome f = new Fantome(new Coordonnees(4, 0));
        assertFalse(f.getEstFrenetique());
        assertFalse(f.estFrenetique());
        f.setEstFrenetique(true);
        assertTrue(f.getEstFrenetique());
        assertTrue(f.estFrenetique());
        f.setEstFrenetique(false);
        assertFalse(f.getEstFrenetique());
        assertFalse(f.estFrenetique());
    }

    @Test
    void testGetEtSetEstElimineEtEstElimine() {
        Fantome f = new Fantome(new Coordonnees(4, 0));
        assertFalse(f.getEstElimine());
        assertFalse(f.estElimine());

        f.setEstElimine(true);
        assertTrue(f.getEstElimine());
        assertTrue(f.estElimine());
    }

    @Test
    void testReinitialiserManche() {
        Fantome f = new Fantome(new Coordonnees(2, 2));
        f.setEstElimine(true);
        f.setEstFrenetique(true);

        f.reinitialiserManche(new Coordonnees(4, 0));
        assertEquals(4, f.getCoordonnees().getX());
        assertEquals(0, f.getCoordonnees().getY());
        assertFalse(f.getEstElimine());
        assertFalse(f.getEstFrenetique());
    }

    @Test
    void testGetDeplacementsValides() {
        PlateauPacman plateau = new PlateauPacman(9);
        plateau.initialiserPacGommes();
        Fantome f1 = new Fantome(new Coordonnees(1, 2));
        Fantome f2 = new Fantome(new Coordonnees(2, 2));
        Pacman pacman = new Pacman(new Coordonnees(1, 3));
        plateau.ajouterFantome(f1);
        plateau.ajouterFantome(f2);
        plateau.ajouterPacman(pacman);

        List<Coordonnees> valides = f1.getDeplacementsValides(plateau);
        // (1,1) contient une Super Pac-gomme non mangée -> interdit
        assertFalse(contient(valides, 1, 1));
        // (2,2) contient un autre fantôme -> interdit
        assertFalse(contient(valides, 2, 2));
        // (1,3) contient Pac-Man -> autorisé
        assertTrue(contient(valides, 1, 3));
        // (0,2) libre -> autorisé
        assertTrue(contient(valides, 0, 2));

        // Fantôme éliminé -> aucun déplacement valide
        f1.setEstElimine(true);
        assertTrue(f1.getDeplacementsValides(plateau).isEmpty());
    }

    @Test
    void testAPacmanEnLigneDeMire() {
        PlateauPacman plateau = new PlateauPacman(9);
        Fantome orange = new Fantome(new Coordonnees(4, 0));
        Fantome bleu = new Fantome(new Coordonnees(4, 2));
        plateau.ajouterFantome(orange);
        plateau.ajouterFantome(bleu);

        // Même colonne sans mur (un autre fantôme ne bloque pas la vue)
        assertTrue(orange.aPacmanEnLigneDeMire(plateau, new Coordonnees(4, 4)));

        // Même ligne sans mur
        orange.setCoordonnees(1, 4);
        assertTrue(orange.aPacmanEnLigneDeMire(plateau, new Coordonnees(6, 4)));

        // Diagonale -> pas en ligne de mire
        assertFalse(orange.aPacmanEnLigneDeMire(plateau, new Coordonnees(6, 5)));

        // Mur sur la trajectoire -> bloque la ligne de mire
        plateau.ajouterMur(new Mur(new Coordonnees(3, 3), new Coordonnees(3, 5)));
        assertFalse(orange.aPacmanEnLigneDeMire(plateau, new Coordonnees(6, 4)));

        // Fantôme éliminé -> false
        orange.setEstElimine(true);
        assertFalse(orange.aPacmanEnLigneDeMire(plateau, new Coordonnees(2, 4)));
    }

    @Test
    void testPreparerTourEtFinDeTour() {
        PlateauPacman plateau = new PlateauPacman(9);
        Pacman pacman = new Pacman(new Coordonnees(4, 4));
        Fantome orange = new Fantome(new Coordonnees(4, 0));
        plateau.ajouterPacman(pacman);
        plateau.ajouterFantome(orange);

        // En ligne de mire -> 2 pas + frénétique
        assertEquals(2, orange.preparerTour(plateau));
        assertTrue(orange.estFrenetique());

        orange.finDeTour();
        assertFalse(orange.estFrenetique());

        // Hors ligne de mire -> 1 pas
        orange.setCoordonnees(2, 0);
        assertEquals(1, orange.preparerTour(plateau));
        assertFalse(orange.estFrenetique());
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
