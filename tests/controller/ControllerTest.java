package controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.util.List;
import model.Coordonnees;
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
        assertTrue(controller.getListeMurs().isEmpty());
        assertEquals(0, controller.getPasRestants());
        assertFalse(controller.estPacmanEnModeSuper());
        assertFalse(controller.estFantomeActifFrenetique());
        assertEquals(0, controller.getViesPacman());
        assertEquals(0, controller.getNbPacGommesMangees());
        assertEquals(2, controller.getInfosJoueursClassique().size());
    }

    @Test
    void testDeplacerPionPlacerMurEtRejouerClassique() {
        controller.initPartie(9, 2, 10);

        List<Coordonnees> valides = controller.getDeplacementsValides();
        assertFalse(valides.isEmpty());
        controller.deplacerPion(valides.get(0));
        assertEquals("Joueur 2 (Bleu)", controller.getNomJoueurActif());

        controller.placerMur(new Coordonnees(2, 4), new Coordonnees(4, 4));
        assertEquals(1, controller.getListeMurs().size());
        assertEquals("Joueur 1 (Jaune)", controller.getNomJoueurActif());

        controller.rejouer();
        assertFalse(controller.estModePacman());
        assertTrue(controller.getListeMurs().isEmpty());
    }

    @Test
    void testInitPartiePacmanAccesseursEtRejouer() {
        controller.initPartiePacman();

        assertTrue(controller.estModePacman());
        assertEquals("Pac-Man", controller.getNomJoueurActif());
        assertEquals(5, controller.getPositionsPions().size());
        assertEquals(5, controller.getIconesPions().size());
        assertEquals(4, controller.getPositionsPacGommesRestantes().size());
        assertEquals(6, controller.getListeMurs().size());
        assertEquals(2, controller.getPasRestants());
        assertEquals(3, controller.getViesPacman());
        assertEquals(0, controller.getNbPacGommesMangees());
        assertFalse(controller.estPacmanEnModeSuper());
        assertFalse(controller.estFantomeActifFrenetique());
        assertNotNull(controller.getPositionPionActif());

        // Pose de mur manuelle ignorée en mode Pac-Man
        controller.placerMur(new Coordonnees(0, 1), new Coordonnees(2, 1));
        assertEquals(6, controller.getListeMurs().size());

        // Déplacement de Pac-Man (1er pas -> reste 1 pas)
        List<Coordonnees> valides = controller.getDeplacementsValides();
        assertFalse(valides.isEmpty());
        controller.deplacerPion(valides.get(0));
        assertEquals(1, controller.getPasRestants());

        controller.rejouer();
        assertTrue(controller.estModePacman());
        assertEquals(6, controller.getListeMurs().size());
        assertEquals(2, controller.getPasRestants());
    }
}
