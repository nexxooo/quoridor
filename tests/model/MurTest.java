package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MurTest {

    @Test
    void testGetCoordonneesFin() {
        Coordonnees fin = new Coordonnees(4, 3);
        Mur mur = new Mur(new Coordonnees(2, 3), fin);
        assertSame(fin, mur.getCoordonneesFin());
    }

    @Test
    void testSetCoordonneesFin() {
        Mur mur = new Mur(new Coordonnees(0, 0), new Coordonnees(0, 0));
        mur.setCoordonneesFin(5, 7);
        assertEquals(5, mur.getCoordonneesFin().getX());
        assertEquals(7, mur.getCoordonneesFin().getY());

        Mur murSansFin = new Mur(new Coordonnees(0, 0), null);
        assertDoesNotThrow(() -> murSansFin.setCoordonneesFin(2, 2));
    }

    @Test
    void testBloquePassageHorizontal() {
        Mur mur = new Mur(new Coordonnees(2, 3), new Coordonnees(4, 3));
        assertTrue(mur.bloquePassage(new Coordonnees(2, 2), new Coordonnees(2, 3)));
        assertTrue(mur.bloquePassage(new Coordonnees(3, 3), new Coordonnees(3, 2)));
        assertFalse(mur.bloquePassage(new Coordonnees(1, 2), new Coordonnees(1, 3)));
        assertFalse(mur.bloquePassage(new Coordonnees(4, 2), new Coordonnees(4, 3)));
        assertFalse(mur.bloquePassage(new Coordonnees(2, 2), new Coordonnees(3, 2)));
    }

    @Test
    void testBloquePassageVertical() {
        Mur mur = new Mur(new Coordonnees(5, 1), new Coordonnees(5, 3));
        assertTrue(mur.bloquePassage(new Coordonnees(4, 1), new Coordonnees(5, 1)));
        assertTrue(mur.bloquePassage(new Coordonnees(5, 2), new Coordonnees(4, 2)));
        assertFalse(mur.bloquePassage(new Coordonnees(4, 0), new Coordonnees(5, 0)));
        assertFalse(mur.bloquePassage(new Coordonnees(4, 3), new Coordonnees(5, 3)));
        assertFalse(mur.bloquePassage(new Coordonnees(4, 1), new Coordonnees(4, 2)));
    }

    @Test
    void testBloquePassageCasLimites() {
        Mur mur = new Mur(new Coordonnees(2, 3), new Coordonnees(4, 3));
        assertFalse(mur.bloquePassage(null, new Coordonnees(2, 3)));
        assertFalse(mur.bloquePassage(new Coordonnees(2, 2), null));
        // Cases non adjacentes
        assertFalse(mur.bloquePassage(new Coordonnees(2, 1), new Coordonnees(2, 3)));
        // Mur invalide (longueur != 2)
        Mur invalide = new Mur(new Coordonnees(0, 0), new Coordonnees(0, 0));
        assertFalse(invalide.bloquePassage(new Coordonnees(0, 0), new Coordonnees(0, 1)));
    }
}
