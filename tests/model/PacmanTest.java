package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class PacmanTest {

    @Test
    void testGetViesEtPerdVieEtEstElimine() {
        Pacman pacman = new Pacman(new Coordonnees(4, 4));
        assertEquals(3, pacman.getVies());
        assertFalse(pacman.estElimine());

        pacman.perdVie();
        assertEquals(2, pacman.getVies());
        assertFalse(pacman.estElimine());

        pacman.perdVie();
        pacman.perdVie();
        assertEquals(0, pacman.getVies());
        assertTrue(pacman.estElimine());

        // Ne descend pas sous 0
        pacman.perdVie();
        assertEquals(0, pacman.getVies());
    }

    @Test
    void testModeSuperEtActiverModeSuper() {
        Pacman pacman = new Pacman(new Coordonnees(4, 4));
        assertFalse(pacman.modeSuper());

        pacman.activerModeSuper(true);
        assertTrue(pacman.modeSuper());

        pacman.activerModeSuper(false);
        assertFalse(pacman.modeSuper());
    }

    @Test
    void testSurPacGommeMangeeEtFinDeTour() {
        Pacman pacman = new Pacman(new Coordonnees(1, 1));
        assertEquals(2, pacman.preparerTour(new PlateauPacman(9)));
        pacman.surPacGommeMangee(null);
        assertFalse(pacman.modeSuper());

        pacman.surPacGommeMangee(new PacGomme(new Coordonnees(1, 1)));
        assertTrue(pacman.modeSuper());

        // Premier finDeTour : reste actif pour le tour suivant
        pacman.finDeTour();
        assertTrue(pacman.modeSuper());

        // Deuxième finDeTour : expire
        pacman.finDeTour();
        assertFalse(pacman.modeSuper());
    }

    @Test
    void testMangePacGomme() {
        PlateauPacman plateau = new PlateauPacman(9);
        plateau.initialiserPacGommes();
        Pacman pacman = new Pacman(new Coordonnees(1, 1));
        plateau.ajouterPacman(pacman);

        assertTrue(pacman.mangePacGomme(plateau));
        assertTrue(pacman.modeSuper());
        // Déjà mangée -> renvoie false
        assertFalse(pacman.mangePacGomme(plateau));
        assertFalse(pacman.mangePacGomme(null));
    }

    @Test
    void testReinitialiserManche() {
        Pacman pacman = new Pacman(new Coordonnees(7, 7));
        pacman.activerModeSuper(true);
        pacman.reinitialiserManche(new Coordonnees(4, 4));

        assertEquals(4, pacman.getCoordonnees().getX());
        assertEquals(4, pacman.getCoordonnees().getY());
        assertFalse(pacman.modeSuper());
    }

    @Test
    void testGetDeplacementsValidesNormalEtSuper() {
        PlateauPacman plateau = new PlateauPacman(9);
        Pacman pacman = new Pacman(new Coordonnees(4, 4));
        Fantome fantome = new Fantome(new Coordonnees(4, 3));
        plateau.ajouterPacman(pacman);
        plateau.ajouterFantome(fantome);

        // Hors mode Super : ne peut pas aller sur la case du fantôme
        List<Coordonnees> normal = pacman.getDeplacementsValides(plateau);
        assertFalse(contient(normal, 4, 3));
        assertEquals(3, normal.size());

        // En mode Super : peut aller sur la case du fantôme
        pacman.activerModeSuper(true);
        List<Coordonnees> modeSuper = pacman.getDeplacementsValides(plateau);
        assertTrue(contient(modeSuper, 4, 3));
        assertEquals(4, modeSuper.size());

        // Éliminé -> aucun déplacement valide
        pacman.perdVie();
        pacman.perdVie();
        pacman.perdVie();
        assertTrue(pacman.getDeplacementsValides(plateau).isEmpty());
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
