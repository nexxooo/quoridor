package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CoordonneesTest {

    @Test
    void testGetXEtGetY() {
        Coordonnees c = new Coordonnees(3, 7);
        assertEquals(3, c.getX());
        assertEquals(7, c.getY());
    }

    @Test
    void testSetXEtSetY() {
        Coordonnees c = new Coordonnees(0, 0);
        c.setX(5);
        c.setY(8);
        assertEquals(5, c.getX());
        assertEquals(8, c.getY());
    }

    @Test
    void testMultiplie() {
        Coordonnees c = new Coordonnees(2, -3);
        Coordonnees res = c.multiplie(4);
        assertSame(c, res);
        assertEquals(8, c.getX());
        assertEquals(-12, c.getY());
    }

    @Test
    void testAdditionne() {
        Coordonnees c = new Coordonnees(4, 5);
        Coordonnees res = c.additionne(new Coordonnees(-1, 3));
        assertSame(c, res);
        assertEquals(3, c.getX());
        assertEquals(8, c.getY());
    }
}
