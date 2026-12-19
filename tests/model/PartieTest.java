package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PartieTest {

    private Partie creerPartieClassique() {
        Plateau plateau = new Plateau(9);
        Joueur j1 = new Joueur("Joueur 1", new Pion(new Coordonnees(4, 8)));
        Joueur j2 = new Joueur("Joueur 2", new Pion(new Coordonnees(4, 0)));
        j1.ajouterMur(10);
        j2.ajouterMur(10);
        plateau.ajouterPion(j1.getPion());
        plateau.ajouterPion(j2.getPion());

        List<Joueur> joueurs = new ArrayList<>();
        joueurs.add(j1);
        joueurs.add(j2);
        return new Partie(plateau, joueurs, new ModeClassique());
    }

    private Partie creerPartiePacmanSansMurs() {
        PlateauPacman plateau = new PlateauPacman(9);
        plateau.initialiserPacGommes();
        Pacman pacman = new Pacman(new Coordonnees(4, 4));
        Fantome f1 = new Fantome(new Coordonnees(4, 0));
        Fantome f2 = new Fantome(new Coordonnees(0, 4));
        plateau.ajouterPacman(pacman);
        plateau.ajouterFantome(f1);
        plateau.ajouterFantome(f2);

        List<Joueur> joueurs = new ArrayList<>();
        joueurs.add(new Joueur("Pac-Man", pacman));
        joueurs.add(new Joueur("Fantôme 1", f1));
        joueurs.add(new Joueur("Fantôme 2", f2));

        Partie partie = new Partie(plateau, joueurs, new ModePacman());
        plateau.viderMurs();
        return partie;
    }

    @Test
    void testAccesseursDeBase() {
        Partie partie = creerPartieClassique();
        assertNotNull(partie.getPlateau());
        assertEquals(2, partie.getJoueurs().size());
        assertEquals("Joueur 1", partie.getJoueurActif().getNom());
        assertEquals("Classique", partie.getStrategy().getNomMode());
        assertFalse(partie.isPartieFinie());
        assertFalse(partie.estFini());
        assertNull(partie.getVainqueur());
        assertEquals("", partie.getNomVainqueur());
    }

    @Test
    void testDeplacerPionEtPasserAuJoueurSuivant() {
        Partie partie = creerPartieClassique();
        assertTrue(partie.deplacerPion(new Coordonnees(4, 7)));
        assertEquals("Joueur 2", partie.getJoueurActif().getNom());

        partie.passerAuJoueurSuivant();
        assertEquals("Joueur 1", partie.getJoueurActif().getNom());
    }

    @Test
    void testPlacerMur() {
        Partie partie = creerPartieClassique();
        assertTrue(partie.placerMur(new Coordonnees(2, 4), new Coordonnees(4, 4)));
        assertEquals(1, partie.getPlateau().getListeMurs().size());
        assertEquals("Joueur 2", partie.getJoueurActif().getNom());

        // Mur en conflit refusé -> le tour ne change pas
        assertFalse(partie.placerMur(new Coordonnees(2, 4), new Coordonnees(4, 4)));
        assertEquals("Joueur 2", partie.getJoueurActif().getNom());
    }

    @Test
    void testSetPartieFinieGetVainqueurEtGetNomVainqueur() {
        Partie partie = creerPartieClassique();
        partie.getJoueurs().get(0).getPion().setCoordonnees(3, 1);

        assertTrue(partie.deplacerPion(new Coordonnees(3, 0)));
        assertTrue(partie.isPartieFinie());
        assertTrue(partie.estFini());
        assertEquals(partie.getJoueurs().get(0), partie.getVainqueur());
        assertEquals("Joueur 1", partie.getNomVainqueur());

        // Plus aucun coup autorisé une fois finie
        assertFalse(partie.deplacerPion(new Coordonnees(3, 1)));

        Partie partieManuelle = creerPartieClassique();
        partieManuelle.setPartieFinie();
        assertTrue(partieManuelle.isPartieFinie());
    }

    @Test
    void testGetPasRestantsEtSautFantomeElimine() {
        Partie partie = creerPartiePacmanSansMurs();
        assertEquals(2, partie.getPasRestants());

        // Élimine Fantôme 1 -> le tour de Pac-Man doit sauter directement à Fantôme 2
        Fantome f1 = ((PlateauPacman) partie.getPlateau()).getListeFantomes().get(0);
        f1.setEstElimine(true);

        assertTrue(partie.deplacerPion(new Coordonnees(4, 3)));
        assertEquals(1, partie.getPasRestants());
        assertTrue(partie.deplacerPion(new Coordonnees(3, 3)));
        assertEquals("Fantôme 2", partie.getJoueurActif().getNom());
    }

    @Test
    void testSwitchStrategy() {
        Partie partie = creerPartieClassique();
        ModeStrategy nouveauMode = new ModePacman();
        partie.switchStrategy(nouveauMode);

        assertSame(nouveauMode, partie.getStrategy());
        assertEquals("Pacman", partie.getStrategy().getNomMode());
    }
}
