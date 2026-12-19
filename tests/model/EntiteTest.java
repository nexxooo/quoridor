package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EntiteTest {

    private static class EntiteConcrete extends Entite {
        EntiteConcrete(Coordonnees coordonnees) {
            super(coordonnees);
        }
    }

    @Test
    void testGetCoordonnees() {
        Coordonnees c = new Coordonnees(2, 6);
        Entite e = new EntiteConcrete(c);
        assertSame(c, e.getCoordonnees());
    }

    @Test
    void testSetCoordonnees() {
        Entite e = new EntiteConcrete(new Coordonnees(1, 1));
        e.setCoordonnees(7, 3);
        assertEquals(7, e.getCoordonnees().getX());
        assertEquals(3, e.getCoordonnees().getY());
    }

    @Test
    void testEstA() {
        Entite e = new EntiteConcrete(new Coordonnees(4, 5));
        assertTrue(e.estA(new Coordonnees(4, 5)));
        assertFalse(e.estA(new Coordonnees(4, 6)));
        assertFalse(e.estA(new Coordonnees(3, 5)));
        assertFalse(e.estA(null));

        Entite sansCoord = new EntiteConcrete(null);
        assertFalse(sansCoord.estA(new Coordonnees(4, 5)));
    }
}
