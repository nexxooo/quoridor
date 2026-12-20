package controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ControllerTest {

    private Controller controller;

    @BeforeEach
    void setUp() {
        assumeFalse(GraphicsEnvironment.isHeadless(),
                "Tests Controller ignorés en environnement headless (nécessite Swing/GUI)");
        controller = new Controller();
    }

    @AfterEach
    void tearDown() {
        for (Frame frame : Frame.getFrames()) {
            frame.dispose();
        }
    }

    @Test
    void testNavigationMenuParametresEtFin() {
        assertDoesNotThrow(() -> controller.demarrer());
        assertDoesNotThrow(() -> controller.showMenu());
        assertDoesNotThrow(() -> controller.showParametres());
        assertDoesNotThrow(() -> controller.showFin());
    }

    @Test
    void testInitPartieClassiqueEtAccesseurs() {
        controller.initPartie(9, 2, 10);

        assertFalse(controller.estModePacman());
        assertEquals("Joueur 1 (Jaune)", controller.getNomJoueurActif());
        assertEquals(2, controller.getPositionsPions().size());
        assertEquals(4, controller.getIconesPions().size());
        assertTrue(controller.getPositionsPacGommesRestantes().isEmpty());
        assertNotNull(controller.getPositionPionActif());
        assertFalse(controller.getDeplacementsValides().isEmpty());
        assertTrue(controller.getCoordonneesMurs().isEmpty());
        assertEquals(1, controller.getPasRestants());
        assertFalse(controller.estPacmanEnModeSuper());
        assertFalse(controller.estFantomeActifFrenetique());
        assertEquals(0, controller.getViesPacman());
        assertEquals(0, controller.getNbPacGommesMangees());
        assertEquals(2, controller.getInfosJoueursClassique().size());
    }

    @Test
    void testDeplacerPionPlacerMurEtRejouerClassique() {
        controller.initPartie(9, 2, 10);

        List<int[]> valides = controller.getDeplacementsValides();
        assertFalse(valides.isEmpty());
        controller.deplacerPion(valides.get(0)[0], valides.get(0)[1]);
        assertEquals("Joueur 2 (Bleu)", controller.getNomJoueurActif());

        controller.placerMur(2, 3, false);
        assertEquals(1, controller.getCoordonneesMurs().size());
        assertEquals("Joueur 1 (Jaune)", controller.getNomJoueurActif());

        controller.rejouer();
        assertFalse(controller.estModePacman());
        assertTrue(controller.getCoordonneesMurs().isEmpty());
    }

    @Test
    void testInitPartiePacmanAccesseursEtRejouer() {
        controller.initPartiePacman();

        assertTrue(controller.estModePacman());
        assertEquals("Pac-Man", controller.getNomJoueurActif());
        assertEquals(5, controller.getPositionsPions().size());
        assertEquals(5, controller.getIconesPions().size());
        assertEquals(4, controller.getPositionsPacGommesRestantes().size());
        assertEquals(6, controller.getCoordonneesMurs().size());
        assertEquals(2, controller.getPasRestants());
        assertEquals(3, controller.getViesPacman());
        assertEquals(0, controller.getNbPacGommesMangees());
        assertFalse(controller.estPacmanEnModeSuper());
        assertFalse(controller.estFantomeActifFrenetique());
        assertNotNull(controller.getPositionPionActif());

        // Pose de mur manuelle ignorée en mode Pac-Man
        controller.placerMur(0, 0, false);
        assertEquals(6, controller.getCoordonneesMurs().size());

        // Déplacement de Pac-Man (1er pas -> reste 1 pas)
        List<int[]> valides = controller.getDeplacementsValides();
        assertFalse(valides.isEmpty());
        controller.deplacerPion(valides.get(0)[0], valides.get(0)[1]);
        assertEquals(1, controller.getPasRestants());

        controller.rejouer();
        assertTrue(controller.estModePacman());
        assertEquals(6, controller.getCoordonneesMurs().size());
        assertEquals(2, controller.getPasRestants());
    }
}
