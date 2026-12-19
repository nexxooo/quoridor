package model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModePacman implements ModeStrategy {
    private static final int PAS_PACMAN = 2;
    private static final int PAS_FANTOME_NORMAL = 1;
    private static final int PAS_FANTOME_FRENETIQUE = 2;

    private final Map<Pion, Coordonnees> positionsDepart = new HashMap<>();
    private int pasRestants = 0;
    private boolean revenirAuPremierJoueur = false;

    @Override
    public String getNomMode() {
        return "Pacman";
    }

    @Override
    public void initialiserPartie(Plateau plateau) {
        enregistrerPositionsDepart(plateau);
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
    public void enregistrerPositionsDepart(Plateau plateau) {
        positionsDepart.clear();
        if (plateau == null || plateau.getListePions() == null) {
            return;
        }
        for (Pion pion : plateau.getListePions()) {
            if (pion != null && pion.getCoordonnees() != null) {
                Coordonnees c = pion.getCoordonnees();
                positionsDepart.put(pion, new Coordonnees(c.getX(), c.getY()));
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
    public void preparerTour(Plateau plateau, Pion pion) {
        this.revenirAuPremierJoueur = false;
        if (pion instanceof Pacman) {
            this.pasRestants = PAS_PACMAN;
        } else if (pion instanceof Fantome) {
            Fantome fantome = (Fantome) pion;
            boolean frenetique = false;
            if (plateau instanceof PlateauPacman) {
                Pacman pacman = ((PlateauPacman) plateau).getPacman();
                if (pacman != null && !pacman.estElimine()) {
                    frenetique = fantome.aPacmanEnLigneDeMire(plateau, pacman.getCoordonnees());
                }
            }
            fantome.setEstFrenetique(frenetique);
            this.pasRestants = frenetique ? PAS_FANTOME_FRENETIQUE : PAS_FANTOME_NORMAL;
        } else {
            this.pasRestants = 1;
        }
    }

    @Override
    public void apresDeplacement(Plateau plateau, Pion pion, List<Joueur> joueurs) {
        if (plateau == null || pion == null) {
            return;
        }

        plateau.traiterArrivee(pion, pion.getCoordonnees());
        if (this.pasRestants > 0) {
            this.pasRestants--;
        }

        if (plateau instanceof PlateauPacman) {
            PlateauPacman plateauPacman = (PlateauPacman) plateau;
            if (plateauPacman.consommerPacmanAttrape()) {
                this.pasRestants = 0;
                if (!Boolean.TRUE.equals(estFini(plateau, joueurs))) {
                    reinitialiserManche(plateauPacman);
                    this.revenirAuPremierJoueur = true;
                }
            }
        }
    }

    @Override
    public void finirTour(Plateau plateau, Pion pion) {
        if (pion instanceof Pacman) {
            ((Pacman) pion).finDeTour();
        } else if (pion instanceof Fantome) {
            ((Fantome) pion).setEstFrenetique(false);
        }
        this.pasRestants = 0;
    }

    @Override
    public int getPasRestants() {
        return pasRestants;
    }

    @Override
    public boolean doitRevenirAuPremierJoueur() {
        boolean res = this.revenirAuPremierJoueur;
        this.revenirAuPremierJoueur = false;
        return res;
    }

    private void reinitialiserManche(PlateauPacman plateauPacman) {
        Pacman pacman = plateauPacman.getPacman();
        if (pacman != null) {
            pacman.reinitialiserManche(positionsDepart.get(pacman));
        }
        for (Fantome fantome : plateauPacman.getListeFantomes()) {
            if (fantome != null) {
                fantome.reinitialiserManche(positionsDepart.get(fantome));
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
