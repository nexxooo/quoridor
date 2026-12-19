package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ModePacmanTest {

    private PlateauPacman creerPlateauPacmanAvecPions() {
        PlateauPacman plateau = new PlateauPacman(9);
        plateau.initialiserPacGommes();
        plateau.ajouterPacman(new Pacman(new Coordonnees(4, 4)));
        plateau.ajouterFantome(new Fantome(new Coordonnees(4, 0)));
        plateau.ajouterFantome(new Fantome(new Coordonnees(0, 4)));
        plateau.ajouterFantome(new Fantome(new Coordonnees(4, 8)));
        plateau.ajouterFantome(new Fantome(new Coordonnees(8, 4)));
        return plateau;
    }

    private List<Joueur> creerListeJoueurs(PlateauPacman plateau) {
        List<Joueur> joueurs = new ArrayList<>();
        joueurs.add(new Joueur("Pac-Man", plateau.getPacman()));
        int idx = 1;
        for (Fantome f : plateau.getListeFantomes()) {
            joueurs.add(new Joueur("Fantôme " + idx++, f));
        }
        return joueurs;
    }

    @Test
    void testGetNomMode() {
        ModePacman mode = new ModePacman();
        assertEquals("Pacman", mode.getNomMode());
    }

    @Test
    void testInitialiserPartieEtEnregistrerPositionsDepart() {
        PlateauPacman plateau = creerPlateauPacmanAvecPions();
        ModePacman mode = new ModePacman();

        mode.initialiserPartie(plateau);
        assertEquals(4, plateau.getListePacGomme().size());
        assertEquals(6, plateau.getListeMurs().size());

        assertDoesNotThrow(() -> mode.enregistrerPositionsDepart(plateau));
    }

    @Test
    void testDeplacerPionEtPlacerMur() {
        PlateauPacman plateau = creerPlateauPacmanAvecPions();
        ModePacman mode = new ModePacman();

        // Pose libre de mur désactivée en mode Pac-Man
        assertFalse(mode.placerMur(plateau, plateau.getPacman(), new Coordonnees(1, 2), new Coordonnees(3, 2)));

        // Déplacement adjacent valide
        assertTrue(mode.deplacerPion(plateau, plateau.getPacman(), new Coordonnees(4, 3)));
        // Déplacement non adjacent refusé
        assertFalse(mode.deplacerPion(plateau, plateau.getPacman(), new Coordonnees(4, 1)));
        assertFalse(mode.deplacerPion(null, plateau.getPacman(), new Coordonnees(4, 3)));
    }

    @Test
    void testPreparerTourGetPasRestantsEtFinirTour() {
        PlateauPacman plateau = creerPlateauPacmanAvecPions();
        Pacman pacman = plateau.getPacman();
        Fantome orange = plateau.getListeFantomes().get(0); // (4, 0) en ligne de mire
        ModePacman mode = new ModePacman();

        // Tour de Pac-Man : 2 pas (E2 niv 1)
        mode.preparerTour(plateau, pacman);
        assertEquals(2, mode.getPasRestants());
        pacman.activerModeSuper(true);
        mode.finirTour(plateau, pacman);
        assertEquals(0, mode.getPasRestants());
        assertFalse(pacman.modeSuper());

        // Fantôme en ligne de mire sans mur : mode frénétique = 2 pas (E3 niv 2)
        mode.preparerTour(plateau, orange);
        assertTrue(orange.getEstFrenetique());
        assertEquals(2, mode.getPasRestants());
        mode.finirTour(plateau, orange);
        assertFalse(orange.getEstFrenetique());
        assertEquals(0, mode.getPasRestants());

        // Fantôme hors ligne de mire : mode normal = 1 pas
        orange.setCoordonnees(2, 0);
        mode.preparerTour(plateau, orange);
        assertFalse(orange.getEstFrenetique());
        assertEquals(1, mode.getPasRestants());
    }

    @Test
    void testApresDeplacementEtDoitRevenirAuPremierJoueur() {
        PlateauPacman plateau = creerPlateauPacmanAvecPions();
        List<Joueur> joueurs = creerListeJoueurs(plateau);
        ModePacman mode = new ModePacman();
        mode.initialiserPartie(plateau);
        plateau.viderMurs();

        Pacman pacman = plateau.getPacman();
        Fantome orange = plateau.getListeFantomes().get(0);

        // Pac-Man mange une Pac-gomme en (1,1)
        mode.preparerTour(plateau, pacman);
        pacman.setCoordonnees(1, 1);
        mode.apresDeplacement(plateau, pacman, joueurs);
        assertEquals(1, mode.getPasRestants());
        assertEquals(1, plateau.getNbPacGommesMangees());
        assertTrue(pacman.modeSuper());
        assertFalse(mode.doitRevenirAuPremierJoueur());

        // Fantôme éliminé par Pac-Man en mode Super (E4 niv 1)
        orange.setCoordonnees(2, 1);
        pacman.setCoordonnees(2, 1);
        mode.apresDeplacement(plateau, pacman, joueurs);
        assertTrue(orange.getEstElimine());

        // Un autre fantôme attrape Pac-Man (hors Super) -> -1 vie + reset manche sauf Pac-gommes (E5 niv 2)
        pacman.activerModeSuper(false);
        Fantome bleu = plateau.getListeFantomes().get(1);
        mode.preparerTour(plateau, bleu);
        bleu.setCoordonnees(2, 1);
        mode.apresDeplacement(plateau, bleu, joueurs);

        assertEquals(2, pacman.getVies());
        assertEquals(0, mode.getPasRestants());
        assertTrue(mode.doitRevenirAuPremierJoueur());
        assertFalse(mode.doitRevenirAuPremierJoueur()); // consommé
        assertEquals(4, pacman.getCoordonnees().getX());
        assertEquals(4, pacman.getCoordonnees().getY());
        assertFalse(orange.getEstElimine());
        assertEquals(1, plateau.getNbPacGommesMangees());
    }

    @Test
    void testEstFiniEtGetNomVainqueur() {
        PlateauPacman plateau = creerPlateauPacmanAvecPions();
        List<Joueur> joueurs = creerListeJoueurs(plateau);
        ModePacman mode = new ModePacman();

        assertFalse(mode.estFini(plateau, joueurs));

        // Victoire de Pac-Man si les 4 Pac-gommes sont mangées (E6 niv 1)
        for (PacGomme g : plateau.getListePacGomme()) {
            g.manger();
        }
        assertTrue(mode.estFini(plateau, joueurs));
        assertEquals("Pac-Man", mode.getNomVainqueur(plateau, joueurs, joueurs.get(0)));

        // Victoire des Fantômes si Pac-Man n'a plus de vies (E6 niv 2)
        PlateauPacman plateau2 = creerPlateauPacmanAvecPions();
        List<Joueur> joueurs2 = creerListeJoueurs(plateau2);
        plateau2.getPacman().perdVie();
        plateau2.getPacman().perdVie();
        plateau2.getPacman().perdVie();
        assertTrue(mode.estFini(plateau2, joueurs2));
        assertEquals("Les Fantômes", mode.getNomVainqueur(plateau2, joueurs2, joueurs2.get(1)));
    }
}
