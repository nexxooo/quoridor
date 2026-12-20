package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.Random;

public class PlateauPacman extends Plateau {
    private static final int NB_MURS_PACMAN = 6;

    private List<PacGomme> listePacGomme;
    private Pacman pacman;
    private List<Fantome> listeFantomes;
    private Random random;

    public PlateauPacman(int taille) {
        super(taille);
        this.listePacGomme = new ArrayList<>();
        this.listeFantomes = new ArrayList<>();
        this.random = new Random();
    }

    public void ajouterPacman(Pacman pacman) {
        if (pacman != null && estDansGrille(pacman.getCoordonnees())) {
            this.pacman = pacman;
            ajouterPion(pacman);
        }
    }

    public void ajouterFantome(Fantome fantome) {
        if (fantome != null && estDansGrille(fantome.getCoordonnees())) {
            this.listeFantomes.add(fantome);
            ajouterPion(fantome);
        }
    }

    public void ajouterPacGomme(PacGomme pacGomme) {
        if (pacGomme != null && estDansGrille(pacGomme.getCoordonnees())) {
            listePacGomme.add(pacGomme);
        }
    }

    public void initialiserPacGommes() {
        listePacGomme.clear();
        int max = getTaille() - 2;
        ajouterPacGomme(new PacGomme(new Coordonnees(1, 1)));
        ajouterPacGomme(new PacGomme(new Coordonnees(max, 1)));
        ajouterPacGomme(new PacGomme(new Coordonnees(1, max)));
        ajouterPacGomme(new PacGomme(new Coordonnees(max, max)));
    }

    // Placement fixe officiel des 6 murs (Figure A des règles Quoridor Pac-Man)
    public void placerMursFixes() {
        viderMurs();
        ajouterMur(new Mur(new Coordonnees(5, 1), new Coordonnees(5, 3)));
        ajouterMur(new Mur(new Coordonnees(1, 3), new Coordonnees(3, 3)));
        ajouterMur(new Mur(new Coordonnees(6, 4), new Coordonnees(8, 4)));
        ajouterMur(new Mur(new Coordonnees(2, 5), new Coordonnees(2, 7)));
        ajouterMur(new Mur(new Coordonnees(7, 6), new Coordonnees(7, 8)));
        ajouterMur(new Mur(new Coordonnees(2, 8), new Coordonnees(4, 8)));
    }

    // Placement aléatoire valide de 6 murs sans conflit ni zone inaccessible
    public void genererMursAleatoires() {
        viderMurs();
        int taille = getTaille();
        List<Mur> candidats = new ArrayList<>();

        for (int y = 1; y < taille; y++) {
            for (int x = 0; x <= taille - 2; x++) {
                candidats.add(new Mur(new Coordonnees(x, y), new Coordonnees(x + 2, y)));
            }
        }
        for (int x = 1; x < taille; x++) {
            for (int y = 0; y <= taille - 2; y++) {
                candidats.add(new Mur(new Coordonnees(x, y), new Coordonnees(x, y + 2)));
            }
        }

        Collections.shuffle(candidats, random);
        List<Mur> choisis = new ArrayList<>();

        for (Mur candidat : candidats) {
            if (choisis.size() >= NB_MURS_PACMAN) {
                break;
            }
            if (!estEnConflitAvecListe(candidat, choisis) && estGrilleConnexe(choisis, candidat)) {
                choisis.add(candidat);
            }
        }

        if (choisis.size() < NB_MURS_PACMAN) {
            placerMursFixes();
            return;
        }

        for (Mur mur : choisis) {
            ajouterMur(mur);
        }
    }

    private boolean estEnConflitAvecListe(Mur candidat, List<Mur> existants) {
        for (Mur m : existants) {
            if (mursEnConflit(candidat.getCoordonnees(), candidat.getCoordonneesFin(),
                    m.getCoordonnees(), m.getCoordonneesFin())) {
                return true;
            }
        }
        return false;
    }

    private boolean mursEnConflit(Coordonnees d1, Coordonnees f1, Coordonnees d2, Coordonnees f2) {
        boolean h1 = (d1.getY() == f1.getY());
        boolean h2 = (d2.getY() == f2.getY());

        if (h1 && h2) {
            if (d1.getY() != d2.getY()) {
                return false;
            }
            int min1 = Math.min(d1.getX(), f1.getX());
            int max1 = Math.max(d1.getX(), f1.getX());
            int min2 = Math.min(d2.getX(), f2.getX());
            int max2 = Math.max(d2.getX(), f2.getX());
            return Math.max(min1, min2) < Math.min(max1, max2);
        }

        if (!h1 && !h2) {
            if (d1.getX() != d2.getX()) {
                return false;
            }
            int min1 = Math.min(d1.getY(), f1.getY());
            int max1 = Math.max(d1.getY(), f1.getY());
            int min2 = Math.min(d2.getY(), f2.getY());
            int max2 = Math.max(d2.getY(), f2.getY());
            return Math.max(min1, min2) < Math.min(max1, max2);
        }

        Coordonnees hDebut = h1 ? d1 : d2;
        Coordonnees hFin = h1 ? f1 : f2;
        Coordonnees vDebut = h1 ? d2 : d1;
        Coordonnees vFin = h1 ? f2 : f1;

        int centreHX = Math.min(hDebut.getX(), hFin.getX()) + 1;
        int centreHY = hDebut.getY();
        int centreVX = vDebut.getX();
        int centreVY = Math.min(vDebut.getY(), vFin.getY()) + 1;

        return centreHX == centreVX && centreHY == centreVY;
    }

    private boolean estGrilleConnexe(List<Mur> mursExistants, Mur murCandidat) {
        int taille = getTaille();
        boolean[][] visite = new boolean[taille][taille];
        Queue<Coordonnees> file = new ArrayDeque<>();

        visite[0][0] = true;
        file.add(new Coordonnees(0, 0));
        int nbVisites = 1;
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

        while (!file.isEmpty()) {
            Coordonnees courante = file.poll();
            for (int[] d : dirs) {
                Coordonnees suivante = new Coordonnees(courante.getX() + d[0], courante.getY() + d[1]);
                if (!estDansGrille(suivante) || visite[suivante.getY()][suivante.getX()]) {
                    continue;
                }
                if (murCandidat.bloquePassage(courante, suivante)) {
                    continue;
                }
                boolean bloque = false;
                for (Mur m : mursExistants) {
                    if (m.bloquePassage(courante, suivante)) {
                        bloque = true;
                        break;
                    }
                }
                if (!bloque) {
                    visite[suivante.getY()][suivante.getX()] = true;
                    file.add(suivante);
                    nbVisites++;
                }
            }
        }
        return nbVisites == taille * taille;
    }

    public boolean aPacGomme(PacGomme pacGomme) {
        if (pacGomme == null || pacGomme.getCoordonnees() == null) {
            return false;
        }
        return aPacGommeNonMangee(pacGomme.getCoordonnees());
    }

    public boolean aPacGommeNonMangee(Coordonnees cible) {
        if (cible == null) {
            return false;
        }
        for (PacGomme gomme : listePacGomme) {
            if (gomme != null && !gomme.estMangee() && gomme.estA(cible)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean estCaseInterditeFantome(Coordonnees c) {
        return aPacGommeNonMangee(c);
    }

    @Override
    public boolean contientPacman(Coordonnees c) {
        return pacman != null && !pacman.estElimine() && pacman.estA(c);
    }

    // Retourne true si Pac-Man a été attrapé (perte d'une vie)
    public boolean collisionPacmanFantome(Pacman p, Fantome f) {
        if (p == null || f == null || f.getEstElimine()) {
            return false;
        }
        if (p.estA(f.getCoordonnees())) {
            if (p.modeSuper()) {
                f.setEstElimine(true);
                return false;
            } else {
                p.perdVie();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean traiterArrivee(Pion pion, Coordonnees cible) {
        if (pion == null || cible == null) {
            return false;
        }
        boolean pacmanAttrape = false;

        if (pion == pacman) {
            for (PacGomme gomme : listePacGomme) {
                if (gomme != null && !gomme.estMangee() && gomme.estA(cible)) {
                    gomme.manger();
                    pion.surPacGommeMangee(gomme);
                    break;
                }
            }
            for (Fantome f : listeFantomes) {
                if (collisionPacmanFantome(pacman, f)) {
                    pacmanAttrape = true;
                }
            }
        } else {
            for (Fantome f : listeFantomes) {
                if (f == pion) {
                    pacmanAttrape = collisionPacmanFantome(pacman, f);
                    break;
                }
            }
        }
        return pacmanAttrape;
    }

    @Override
    public boolean objectifModeTermine() {
        if (listePacGomme.isEmpty()) {
            return false;
        }
        for (PacGomme gomme : listePacGomme) {
            if (gomme != null && !gomme.estMangee()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<Coordonnees> getPositionsPacGommesRestantes() {
        List<Coordonnees> positions = new ArrayList<>();
        for (PacGomme gomme : listePacGomme) {
            if (gomme != null && !gomme.estMangee() && gomme.getCoordonnees() != null) {
                positions.add(gomme.getCoordonnees());
            }
        }
        return positions;
    }

    @Override
    public boolean estPacmanEnModeSuper() {
        return pacman != null && pacman.modeSuper();
    }

    public Pacman getPacman() {
        return pacman;
    }

    public List<Fantome> getListeFantomes() {
        return listeFantomes;
    }

    public List<PacGomme> getListePacGomme() {
        return listePacGomme;
    }

    @Override
    public int getNbPacGommesMangees() {
        int count = 0;
        for (PacGomme gomme : listePacGomme) {
            if (gomme != null && gomme.estMangee()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public int getNbViesPacman() {
        return (pacman != null) ? pacman.getVies() : 0;
    }

    @Override
    public int getScoreFantomes() {
        return (pacman != null) ? (3 - pacman.getVies()) : 0;
    }

    @Override
    public void preparerMode() {
        if (listePacGomme.isEmpty()) {
            initialiserPacGommes();
        }
        if (getListeMurs().isEmpty()) {
            genererMursAleatoires();
        }
    }

    @Override
    public void reinitialiserManche() {
        if (pacman != null) {
            pacman.reinitialiserManche(pacman.getPositionDepart());
        }
        for (Fantome fantome : listeFantomes) {
            if (fantome != null) {
                fantome.reinitialiserManche(fantome.getPositionDepart());
            }
        }
    }

    @Override
    public Coordonnees getPositionPacman() {
        if (pacman == null || pacman.estElimine()) {
            return null;
        }
        return pacman.getCoordonnees();
    }

    @Override
    public boolean estPacmanElimine() {
        return pacman != null && pacman.estElimine();
    }
}
