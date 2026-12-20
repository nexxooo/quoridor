package model;

import java.util.List;

public class ModePacman implements ModeStrategy {
    private static final int PAS_PACMAN = 2;
    private static final int PAS_FANTOME_NORMAL = 1;
    private static final int PAS_FANTOME_FRENETIQUE = 2;

    @Override
    public String getNomMode() {
        return "Pacman";
    }

    @Override
    public void initialiserPartie(Plateau plateau) {
        if (plateau instanceof PlateauPacman) {
            PlateauPacman plateauPacman = (PlateauPacman) plateau;
            if (plateauPacman.getListePacGomme().isEmpty()) {
                plateauPacman.initialiserPacGommes();
            }
            if (plateauPacman.getListeMurs().isEmpty()) {
                plateauPacman.genererMursAleatoires();
            }
        }
    }

    @Override
    public Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible) {
        if (plateau == null || pion == null || cible == null || pion.estElimine()) {
            return false;
        }

        List<Coordonnees> valides = pion.getDeplacementsValides(plateau);
        if (valides == null) {
            return false;
        }

        for (Coordonnees c : valides) {
            if (c.getX() == cible.getX() && c.getY() == cible.getY()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin) {
        // En mode Pac-Man, les 6 barrières sont fixes pendant la partie
        return false;
    }

    @Override
    public int calculerPasTour(Plateau plateau, Pion pion) {
        if (pion instanceof Pacman) {
            return PAS_PACMAN;
        }
        if (pion instanceof Fantome) {
            Fantome fantome = (Fantome) pion;
            boolean frenetique = false;
            if (plateau instanceof PlateauPacman) {
                Pacman pacman = ((PlateauPacman) plateau).getPacman();
                if (pacman != null && !pacman.estElimine()) {
                    frenetique = fantome.aPacmanEnLigneDeMire(plateau, pacman.getCoordonnees());
                }
            }
            fantome.setEstFrenetique(frenetique);
            return frenetique ? PAS_FANTOME_FRENETIQUE : PAS_FANTOME_NORMAL;
        }
        return 1;
    }

    @Override
    public boolean apresDeplacement(Plateau plateau, Pion pion, List<Joueur> joueurs) {
        if (plateau == null || pion == null) {
            return false;
        }

        boolean pacmanAttrape = plateau.traiterArrivee(pion, pion.getCoordonnees());
        if (pacmanAttrape && plateau instanceof PlateauPacman && !Boolean.TRUE.equals(estFini(plateau, joueurs))) {
            reinitialiserManche((PlateauPacman) plateau);
            return true;
        }
        return false;
    }

    @Override
    public void finirTour(Plateau plateau, Pion pion) {
        if (pion instanceof Pacman) {
            ((Pacman) pion).finDeTour();
        } else if (pion instanceof Fantome) {
            ((Fantome) pion).setEstFrenetique(false);
        }
    }

    private void reinitialiserManche(PlateauPacman plateauPacman) {
        Pacman pacman = plateauPacman.getPacman();
        if (pacman != null) {
            pacman.reinitialiserManche(pacman.getPositionDepart());
        }
        for (Fantome fantome : plateauPacman.getListeFantomes()) {
            if (fantome != null) {
                fantome.reinitialiserManche(fantome.getPositionDepart());
            }
        }
    }

    @Override
    public Boolean estFini(Plateau plateau, List<Joueur> joueurs) {
        if (plateau == null || joueurs == null || joueurs.isEmpty()) {
            return false;
        }

        if (plateau.objectifModeTermine()) {
            return true;
        }

        if (plateau instanceof PlateauPacman) {
            Pacman pacman = ((PlateauPacman) plateau).getPacman();
            if (pacman != null && pacman.estElimine()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getNomVainqueur(Plateau plateau, List<Joueur> joueurs, Joueur joueurActif) {
        if (plateau != null && plateau.objectifModeTermine()) {
            return "Pac-Man";
        }
        return "Les Fantômes";
    }
}
