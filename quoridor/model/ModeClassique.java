package model;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class ModeClassique implements ModeStrategy {
    public String getNomMode(){
        return "Classique";
    }

    private final Map<Pion, Coordonnees> positionsDepart = new HashMap<>();

    @Override
    public void initialiserPartie(Plateau plateau) {
    /*
    A appeler quand les pions sont placés, mais avant le premier tour
     */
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
    public void enregistrerPositionsDepart(Plateau plateau){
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

    public Boolean estFini(Plateau plateau, List<Joueur> joueurs){
        if (plateau == null || joueurs == null || joueurs.isEmpty()) {
            return false;
        }

        int taille = plateau.getTaille();

        for (Joueur joueur : joueurs) {
            if (joueur == null || joueur.getPion() == null || joueur.getPion().getCoordonnees() == null) {
                continue;
            }

            Pion pion = joueur.getPion();
            Coordonnees depart = positionsDepart.get(pion);
            Coordonnees actuelle = pion.getCoordonnees();

            if (aAtteintLigneArrivee(depart, actuelle, taille)) {
                return true;
            }
        }

        return false;
    }

    private boolean aAtteintLigneArrivee(Coordonnees depart, Coordonnees actuelle, int taille) {
        if (depart == null || actuelle == null) {
            return false;
        }

        int milieu = taille / 2;

        // Départ au milieu de la ligne du haut ou du bas
        if (depart.getX() == milieu) {
            if (depart.getY() == 0) {
                return actuelle.getY() == taille - 1;
            }
            if (depart.getY() == taille - 1) {
                return actuelle.getY() == 0;
            }
        }

        // Départ au milieu de la colonne de gauche ou de droite (utile à 4 joueurs ou plateau tourné)
        if (depart.getY() == milieu) {
            if (depart.getX() == 0) {
                return actuelle.getX() == taille - 1;
            }
            if (depart.getX() == taille - 1) {
                return actuelle.getX() == 0;
            }
        }

        return false;
    }

    public Boolean deplacerPion(Plateau plateau, Pion pion, Coordonnees cible){
        if (plateau == null || pion == null || cible == null) {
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

    public Boolean placerMur(Plateau plateau, Pion pion, Coordonnees debut, Coordonnees fin) {
        if (plateau == null || debut == null || fin == null) {
            return false;
        }

        int taille = plateau.getTaille();
        int x1 = debut.getX();
        int y1 = debut.getY();
        int x2 = fin.getX();
        int y2 = fin.getY();

        boolean horizontal = (y1 == y2 && Math.abs(x2 - x1) == 2);
        boolean vertical = (x1 == x2 && Math.abs(y2 - y1) == 2);

        if (!horizontal && !vertical) {
            return false;
        }

        // Vérification que le mur reste strictement à l'intérieur des fentes du plateau
        if (horizontal) {
            int xMin = Math.min(x1, x2);
            int xMax = Math.max(x1, x2);
            if (y1 <= 0 || y1 >= taille || xMin < 0 || xMax > taille) {
                return false;
            }
        } else {
            int yMin = Math.min(y1, y2);
            int yMax = Math.max(y1, y2);
            if (x1 <= 0 || x1 >= taille || yMin < 0 || yMax > taille) {
                return false;
            }
        }

        // Vérification de non-chevauchement et non-croisement avec les murs existants
        for (Mur existant : plateau.getListeMurs()) {
            if (existant == null || existant.getCoordonnees() == null || existant.getCoordonneesFin() == null) {
                continue;
            }
            if (mursEnConflit(debut, fin, existant.getCoordonnees(), existant.getCoordonneesFin())) {
                return false;
            }
        }

        // Vérification qu'aucun joueur n'est totalement bloqué (BFS)
        Mur murCandidat = new Mur(new Coordonnees(x1, y1), new Coordonnees(x2, y2));
        for (Map.Entry<Pion, Coordonnees> entry : positionsDepart.entrySet()) {
            Pion p = entry.getKey();
            Coordonnees depart = entry.getValue();
            if (p == null || p.getCoordonnees() == null || depart == null) {
                continue;
            }
            if (!peutAtteindreArrivee(plateau, murCandidat, p.getCoordonnees(), depart)) {
                return false;
            }
        }

        return true;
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

        // Un mur horizontal et un mur vertical : conflit uniquement s'ils se croisent en leur centre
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

    private boolean peutAtteindreArrivee(Plateau plateau, Mur murCandidat, Coordonnees positionActuelle, Coordonnees depart) {
        int taille = plateau.getTaille();
        boolean[][] visite = new boolean[taille][taille];
        Queue<Coordonnees> file = new ArrayDeque<>();

        int startX = positionActuelle.getX();
        int startY = positionActuelle.getY();
        if (!plateau.estDansGrille(positionActuelle)) {
            return false;
        }

        visite[startY][startX] = true;
        file.add(positionActuelle);

        int[][] directions = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

        while (!file.isEmpty()) {
            Coordonnees courante = file.poll();
            if (aAtteintLigneArrivee(depart, courante, taille)) {
                return true;
            }
            for (int[] d : directions) {
                Coordonnees suivante = new Coordonnees(courante.getX() + d[0], courante.getY() + d[1]);
                if (!plateau.estDansGrille(suivante)) {
                    continue;
                }
                if (visite[suivante.getY()][suivante.getX()]) {
                    continue;
                }
                if (plateau.aUnMurEntre(courante, suivante) || murCandidat.bloquePassage(courante, suivante)) {
                    continue;
                }
                visite[suivante.getY()][suivante.getX()] = true;
                file.add(suivante);
            }
        }
        return false;
    }

    @Override
    public void preparerTour(Plateau plateau, Pion pion) {
    }

    @Override
    public void apresDeplacement(Plateau plateau, Pion pion, List<Joueur> joueurs) {
    }

    @Override
    public void finirTour(Plateau plateau, Pion pion) {
    }

    @Override
    public int getPasRestants() {
        return 0;
    }

    @Override
    public boolean doitRevenirAuPremierJoueur() {
        return false;
    }

    @Override
    public String getNomVainqueur(Plateau plateau, List<Joueur> joueurs, Joueur joueurActif) {
        return (joueurActif != null) ? joueurActif.getNom() : "";
    }
}
