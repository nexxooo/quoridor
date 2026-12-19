package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PacGommeTest {

    @Test
    void testEstMangeeInitialementFalse() {
        PacGomme gomme = new PacGomme(new Coordonnees(1, 1));
        assertFalse(gomme.estMangee());
    }

    @Test
    void testManger() {
        PacGomme gomme = new PacGomme(new Coordonnees(7, 7));
        gomme.manger();
        assertTrue(gomme.estMangee());
    }
}
