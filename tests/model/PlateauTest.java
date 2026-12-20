package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class PlateauTest {

    @Test
    void testGetTailleEtListesInitiales() {
        Plateau plateau = new Plateau(9);
        assertEquals(9, plateau.getTaille());
        assertTrue(plateau.getListePions().isEmpty());
        assertTrue(plateau.getListeMurs().isEmpty());
    }

    @Test
    void testEstDansGrilleEtEstBorneMurValide() {
        Plateau plateau = new Plateau(9);
        assertTrue(plateau.estDansGrille(new Coordonnees(0, 0)));
        assertTrue(plateau.estDansGrille(new Coordonnees(8, 8)));
        assertFalse(plateau.estDansGrille(new Coordonnees(9, 8)));
        assertFalse(plateau.estDansGrille(new Coordonnees(-1, 0)));
        assertFalse(plateau.estDansGrille(null));

        assertTrue(plateau.estBorneMurValide(new Coordonnees(0, 0)));
        assertTrue(plateau.estBorneMurValide(new Coordonnees(9, 9)));
        assertFalse(plateau.estBorneMurValide(new Coordonnees(10, 0)));
        assertFalse(plateau.estBorneMurValide(null));
    }

    @Test
    void testAjouterPionEtEstCaseLibre() {
        Plateau plateau = new Plateau(9);
        Pion pion = new Pion(new Coordonnees(4, 4));
        plateau.ajouterPion(pion);
        plateau.ajouterPion(new Pion(new Coordonnees(99, 99))); // hors grille ignoré

        assertEquals(1, plateau.getListePions().size());
        assertFalse(plateau.estCaseLibre(new Coordonnees(4, 4)));
        assertTrue(plateau.estCaseLibre(new Coordonnees(4, 5)));

        // Pion éliminé ne bloque plus la case
        Fantome fantome = new Fantome(new Coordonnees(2, 2));
        plateau.ajouterPion(fantome);
        assertFalse(plateau.estCaseLibre(new Coordonnees(2, 2)));
        fantome.setEstElimine(true);
        assertTrue(plateau.estCaseLibre(new Coordonnees(2, 2)));
    }

    @Test
    void testAjouterMurViderMursEtAUnMurEntre() {
        Plateau plateau = new Plateau(9);
        Mur mur = new Mur(new Coordonnees(2, 3), new Coordonnees(4, 3));
        plateau.ajouterMur(mur);
        plateau.ajouterMur(new Mur(new Coordonnees(-1, 0), new Coordonnees(1, 0))); // invalide ignoré

        assertEquals(1, plateau.getListeMurs().size());
        assertTrue(plateau.aUnMurEntre(new Coordonnees(2, 2), new Coordonnees(2, 3)));
        assertFalse(plateau.aUnMurEntre(new Coordonnees(0, 0), new Coordonnees(0, 1)));
        assertFalse(plateau.aUnMurEntre(null, new Coordonnees(0, 1)));

        plateau.viderMurs();
        assertTrue(plateau.getListeMurs().isEmpty());
        assertFalse(plateau.aUnMurEntre(new Coordonnees(2, 2), new Coordonnees(2, 3)));
    }

    @Test
    void testReinitialiser() {
        Plateau plateau = new Plateau(9);
        plateau.ajouterPion(new Pion(new Coordonnees(4, 4)));
        plateau.ajouterMur(new Mur(new Coordonnees(1, 1), new Coordonnees(3, 1)));

        plateau.reinitialiser();
        assertTrue(plateau.getListePions().isEmpty());
        assertTrue(plateau.getListeMurs().isEmpty());
    }

    @Test
    void testObserversAddRemoveEtNotify() {
        Plateau plateau = new Plateau(9);
        AtomicInteger nbMurs = new AtomicInteger(0);
        AtomicInteger nbPions = new AtomicInteger(0);

        Observer obs = new Observer() {
            @Override
            public void updateMurs() {
                nbMurs.incrementAndGet();
            }

            @Override
            public void updatePions() {
                nbPions.incrementAndGet();
            }
        };

        plateau.addObserver(obs);
        plateau.addObserver(obs); // pas de doublon
        plateau.notifyObserversMurs();
        plateau.notifyObserversPions();
        assertEquals(1, nbMurs.get());
        assertEquals(1, nbPions.get());

        plateau.removeObserver(obs);
        plateau.notifyObserversMurs();
        plateau.notifyObserversPions();
        assertEquals(1, nbMurs.get());
        assertEquals(1, nbPions.get());
    }

    @Test
    void testMethodesParDefautModeClassique() {
        Plateau plateau = new Plateau(9);
        assertFalse(plateau.estCaseInterditeFantome(new Coordonnees(1, 1)));
        assertFalse(plateau.contientPacman(new Coordonnees(4, 4)));
        assertFalse(plateau.objectifModeTermine());
        assertFalse(plateau.traiterArrivee(new Pion(new Coordonnees(4, 4)), new Coordonnees(4, 4)));
        assertTrue(plateau.getPositionsPacGommesRestantes().isEmpty());
        assertFalse(plateau.estPacmanEnModeSuper());
        assertEquals(0, plateau.getNbViesPacman());
        assertEquals(0, plateau.getNbPacGommesMangees());
        assertEquals(0, plateau.getScoreFantomes());
        assertNull(plateau.getPositionPacman());
        assertFalse(plateau.estPacmanElimine());
        assertDoesNotThrow(() -> plateau.preparerMode());
        assertDoesNotThrow(() -> plateau.reinitialiserManche());
    }
}
