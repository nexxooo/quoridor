package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class JoueurTest {

    @Test
    void testGetNomEtGetPion() {
        Pion pion = new Pion(new Coordonnees(4, 8));
        Joueur joueur = new Joueur("Joueur 1", pion);

        assertEquals("Joueur 1", joueur.getNom());
        assertSame(pion, joueur.getPion());
    }

    @Test
    void testDeplacerPionEtGetNombreDeplacements() {
        Pion pion = new Pion(new Coordonnees(4, 8));
        Joueur joueur = new Joueur("Joueur 1", pion);
        assertEquals(0, joueur.getNombreDeplacements());

        joueur.deplacerPion(new Coordonnees(4, 7));
        assertEquals(4, pion.getCoordonnees().getX());
        assertEquals(7, pion.getCoordonnees().getY());
        assertEquals(1, joueur.getNombreDeplacements());

        joueur.deplacerPion(null);
        assertEquals(1, joueur.getNombreDeplacements());
    }

    @Test
    void testAjouterMurGetListeMursEtGetNombreMursRestants() {
        Joueur joueur = new Joueur("Joueur 1", new Pion(new Coordonnees(4, 8)));
        assertEquals(0, joueur.getNombreMursRestants());
        assertTrue(joueur.getListeMurs().isEmpty());

        joueur.ajouterMur(-3);
        assertEquals(0, joueur.getNombreMursRestants());

        joueur.ajouterMur(10);
        assertEquals(10, joueur.getNombreMursRestants());
        assertEquals(10, joueur.getListeMurs().size());
    }

    @Test
    void testPlacerMurEtGetNombreMursPlaces() {
        Joueur joueur = new Joueur("Joueur 1", new Pion(new Coordonnees(4, 8)));
        // Sans mur en réserve
        assertNull(joueur.placerMur(new Coordonnees(2, 3), new Coordonnees(4, 3)));
        assertEquals(0, joueur.getNombreMursPlaces());

        joueur.ajouterMur(2);
        Mur mur = joueur.placerMur(new Coordonnees(2, 3), new Coordonnees(4, 3));
        assertNotNull(mur);
        assertEquals(2, mur.getCoordonnees().getX());
        assertEquals(3, mur.getCoordonnees().getY());
        assertEquals(4, mur.getCoordonneesFin().getX());
        assertEquals(3, mur.getCoordonneesFin().getY());
        assertEquals(1, joueur.getNombreMursRestants());
        assertEquals(1, joueur.getNombreMursPlaces());

        assertNull(joueur.placerMur(null, new Coordonnees(4, 3)));
        assertEquals(1, joueur.getNombreMursRestants());
    }
}
