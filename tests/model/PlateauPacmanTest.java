package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PlateauPacmanTest {

    @Test
    void testAjouterPacmanFantomeEtPacGomme() {
        PlateauPacman plateau = new PlateauPacman(9);
        Pacman pacman = new Pacman(new Coordonnees(4, 4));
        Fantome fantome = new Fantome(new Coordonnees(4, 0));
        PacGomme gomme = new PacGomme(new Coordonnees(1, 1));

        plateau.ajouterPacman(pacman);
        plateau.ajouterFantome(fantome);
        plateau.ajouterPacGomme(gomme);

        assertSame(pacman, plateau.getPacman());
        assertEquals(1, plateau.getListeFantomes().size());
        assertSame(fantome, plateau.getListeFantomes().get(0));
        assertEquals(1, plateau.getListePacGomme().size());
        assertTrue(plateau.contientPacman(new Coordonnees(4, 4)));
        assertFalse(plateau.contientPacman(new Coordonnees(4, 0)));
    }

    @Test
    void testInitialiserPacGommesEtDetection() {
        PlateauPacman plateau = new PlateauPacman(9);
        plateau.initialiserPacGommes();

        assertEquals(4, plateau.getListePacGomme().size());
        assertEquals(4, plateau.getPositionsPacGommesRestantes().size());
        assertTrue(plateau.aPacGommeNonMangee(new Coordonnees(1, 1)));
        assertTrue(plateau.aPacGommeNonMangee(new Coordonnees(7, 1)));
        assertTrue(plateau.aPacGommeNonMangee(new Coordonnees(1, 7)));
        assertTrue(plateau.aPacGommeNonMangee(new Coordonnees(7, 7)));
        assertTrue(plateau.aPacGomme(new PacGomme(new Coordonnees(1, 1))));
        assertTrue(plateau.estCaseInterditeFantome(new Coordonnees(1, 1)));
        assertFalse(plateau.aPacGommeNonMangee(new Coordonnees(4, 4)));
        assertFalse(plateau.aPacGomme(null));
    }

    @Test
    void testPlacerMursFixesEtGenererMursAleatoires() {
        PlateauPacman plateau = new PlateauPacman(9);
        plateau.placerMursFixes();
        assertEquals(6, plateau.getListeMurs().size());

        for (int i = 0; i < 30; i++) {
            plateau.genererMursAleatoires();
            assertEquals(6, plateau.getListeMurs().size());
        }
    }

    @Test
    void testCollisionPacmanFantomeNormalEtSuper() {
        PlateauPacman plateau = new PlateauPacman(9);
        Pacman pacman = new Pacman(new Coordonnees(4, 4));
        Fantome fantome = new Fantome(new Coordonnees(4, 4));
        plateau.ajouterPacman(pacman);
        plateau.ajouterFantome(fantome);

        // Sans mode Super -> Pac-Man perd 1 vie et renvoie true
        assertTrue(plateau.collisionPacmanFantome(pacman, fantome));
        assertEquals(2, plateau.getNbViesPacman());
        assertEquals(1, plateau.getScoreFantomes());

        // En mode Super -> fantôme éliminé et renvoie false
        pacman.activerModeSuper(true);
        assertTrue(plateau.estPacmanEnModeSuper());
        assertFalse(plateau.collisionPacmanFantome(pacman, fantome));
        assertTrue(fantome.getEstElimine());
        assertEquals(2, plateau.getNbViesPacman());
    }

    @Test
    void testTraiterArriveeEtObjectifModeTermine() {
        PlateauPacman plateau = new PlateauPacman(9);
        plateau.initialiserPacGommes();
        Pacman pacman = new Pacman(new Coordonnees(1, 1));
        plateau.ajouterPacman(pacman);

        assertFalse(plateau.objectifModeTermine());
        assertEquals(0, plateau.getNbPacGommesMangees());

        assertFalse(plateau.traiterArrivee(pacman, new Coordonnees(1, 1)));
        assertEquals(1, plateau.getNbPacGommesMangees());
        assertEquals(3, plateau.getPositionsPacGommesRestantes().size());
        assertTrue(pacman.modeSuper());
        assertFalse(plateau.aPacGommeNonMangee(new Coordonnees(1, 1)));
        assertFalse(plateau.objectifModeTermine());

        for (PacGomme g : plateau.getListePacGomme()) {
            g.manger();
        }
        assertEquals(4, plateau.getNbPacGommesMangees());
        assertTrue(plateau.objectifModeTermine());
    }

    @Test
    void testPreparerModeReinitialiserMancheEtEtatPacman() {
        PlateauPacman plateau = new PlateauPacman(9);
        Pacman pacman = new Pacman(new Coordonnees(4, 4));
        Fantome orange = new Fantome(new Coordonnees(4, 0));
        plateau.ajouterPacman(pacman);
        plateau.ajouterFantome(orange);

        plateau.preparerMode();
        assertEquals(4, plateau.getListePacGomme().size());
        assertEquals(6, plateau.getListeMurs().size());
        assertEquals(4, plateau.getPositionPacman().getX());
        assertFalse(plateau.estPacmanElimine());

        pacman.setCoordonnees(2, 2);
        orange.setCoordonnees(2, 3);
        orange.setEstElimine(true);
        plateau.reinitialiserManche();

        assertEquals(4, pacman.getCoordonnees().getX());
        assertEquals(4, pacman.getCoordonnees().getY());
        assertEquals(4, orange.getCoordonnees().getX());
        assertEquals(0, orange.getCoordonnees().getY());
        assertFalse(orange.estElimine());

        pacman.perdVie();
        pacman.perdVie();
        pacman.perdVie();
        assertTrue(plateau.estPacmanElimine());
        assertNull(plateau.getPositionPacman());
    }
}
