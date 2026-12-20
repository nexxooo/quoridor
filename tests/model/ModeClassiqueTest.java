package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ModeClassiqueTest {

    @Test
    void testGetNomMode() {
        ModeClassique mode = new ModeClassique();
        assertEquals("Classique", mode.getNomMode());
    }

    @Test
    void testInitialiserPartieEtEstFini() {
        Plateau plateau = new Plateau(9);
        Pion p1 = new Pion(new Coordonnees(4, 8));
        Pion p2 = new Pion(new Coordonnees(4, 0));
        plateau.ajouterPion(p1);
        plateau.ajouterPion(p2);

        List<Joueur> joueurs = new ArrayList<>();
        joueurs.add(new Joueur("J1", p1));
        joueurs.add(new Joueur("J2", p2));

        ModeClassique mode = new ModeClassique();
        mode.initialiserPartie(plateau);
        assertFalse(mode.estFini(plateau, joueurs));

        // p1 atteint la ligne opposée y = 0
        p1.setCoordonnees(3, 0);
        assertTrue(mode.estFini(plateau, joueurs));

        // Cas 4 joueurs : pion parti du bord gauche (0, 4) -> arrivée en x = 8
        Plateau plateau4J = new Plateau(9);
        Pion pGauche = new Pion(new Coordonnees(0, 4));
        plateau4J.ajouterPion(pGauche);
        List<Joueur> joueurs4J = new ArrayList<>();
        joueurs4J.add(new Joueur("JGauche", pGauche));
        assertFalse(mode.estFini(plateau4J, joueurs4J));

        pGauche.setCoordonnees(8, 2);
        assertTrue(mode.estFini(plateau4J, joueurs4J));
    }

    @Test
    void testDeplacerPion() {
        Plateau plateau = new Plateau(9);
        Pion pion = new Pion(new Coordonnees(4, 8));
        plateau.ajouterPion(pion);

        ModeClassique mode = new ModeClassique();
        assertTrue(mode.deplacerPion(plateau, pion, new Coordonnees(4, 7)));
        assertFalse(mode.deplacerPion(plateau, pion, new Coordonnees(4, 6)));
        assertFalse(mode.deplacerPion(null, pion, new Coordonnees(4, 7)));
    }

    @Test
    void testPlacerMurValideConflitEtBlocageTotal() {
        Plateau plateau = new Plateau(9);
        Pion p1 = new Pion(new Coordonnees(4, 8));
        Pion p2 = new Pion(new Coordonnees(4, 0));
        plateau.ajouterPion(p1);
        plateau.ajouterPion(p2);

        ModeClassique mode = new ModeClassique();
        mode.initialiserPartie(plateau);

        // Mur valide
        assertTrue(mode.placerMur(plateau, p1, new Coordonnees(2, 4), new Coordonnees(4, 4)));
        plateau.ajouterMur(new Mur(new Coordonnees(2, 4), new Coordonnees(4, 4)));

        // Chevauchement partiel refusé
        assertFalse(mode.placerMur(plateau, p2, new Coordonnees(3, 4), new Coordonnees(5, 4)));

        // Croisement refusé
        assertFalse(mode.placerMur(plateau, p2, new Coordonnees(3, 3), new Coordonnees(3, 5)));

        // Hors bornes / longueur invalide refusés
        assertFalse(mode.placerMur(plateau, p2, new Coordonnees(0, 0), new Coordonnees(2, 0)));
        assertFalse(mode.placerMur(plateau, p2, new Coordonnees(1, 1), new Coordonnees(2, 2)));

        // Blocage total de p2 en (4, 0) refusé (BFS)
        plateau.ajouterMur(new Mur(new Coordonnees(4, 0), new Coordonnees(4, 2)));
        plateau.ajouterMur(new Mur(new Coordonnees(5, 0), new Coordonnees(5, 2)));
        assertFalse(mode.placerMur(plateau, p1, new Coordonnees(3, 2), new Coordonnees(5, 2)));
    }

    @Test
    void testMethodesCycleDeTourEtGetNomVainqueur() {
        Plateau plateau = new Plateau(9);
        Pion p1 = new Pion(new Coordonnees(4, 8));
        Joueur j1 = new Joueur("Joueur 1", p1);
        List<Joueur> joueurs = new ArrayList<>();
        joueurs.add(j1);

        ModeClassique mode = new ModeClassique();
        assertEquals(1, mode.calculerPasTour(plateau, p1));
        assertFalse(mode.apresDeplacement(plateau, p1, joueurs));
        assertDoesNotThrow(() -> mode.finirTour(plateau, p1));
        assertEquals("Joueur 1", mode.getNomVainqueur(plateau, joueurs, j1));
        assertEquals("", mode.getNomVainqueur(plateau, joueurs, null));
    }
}
