package model;

public class Mur extends Entite{
    private Coordonnees coordonneesFin;

    public Mur(Coordonnees debut, Coordonnees fin) {
        super(debut);
        this.coordonneesFin = fin;
    }

    public Coordonnees getCoordonneesFin() {
        return coordonneesFin;
    }


    public void setCoordonneesFin(int x, int y){
        if (coordonneesFin != null) {
            this.coordonneesFin.setX(x);
            this.coordonneesFin.setY(y);
        }
    }



    public boolean bloquePassage(Coordonnees c1, Coordonnees c2) {
        Coordonnees debut = getCoordonnees();
        if (debut == null || coordonneesFin == null || c1 == null || c2 == null) {
            return false;
        }

        int x1 = c1.getX();
        int y1 = c1.getY();
        int x2 = c2.getX();
        int y2 = c2.getY();

        // Vérifie que c1 et c2 sont deux cases orthogonales adjacentes (distance de 1 case)
        if (Math.abs(x1 - x2) + Math.abs(y1 - y2) != 1) {
            return false;
        }

        int xd1 = debut.getX();
        int yd1 = debut.getY();
        int xd2 = coordonneesFin.getX();
        int yd2 = coordonneesFin.getY();

        // Cas 1 : barrière horizontale de longueur 2 (de xMin à xMax, sur l'arête horizontale yd1)
        if (yd1 == yd2 && Math.abs(xd2 - xd1) == 2) {
            int xMin = Math.min(xd1, xd2);
            int xMax = Math.max(xd1, xd2);

            // Passage vertical : même colonne x, et cases de part et d'autre de la ligne yd1
            if (x1 == x2 && x1 >= xMin && x1 < xMax) {
                int yBas = Math.min(y1, y2);
                int yHaut = Math.max(y1, y2);
                return yBas == yd1 - 1 && yHaut == yd1;
            }
            return false;
        }

        // Cas 2 : barrière verticale de longueur 2 (de yMin à yMax, sur l'arête verticale xd1)
        if (xd1 == xd2 && Math.abs(yd2 - yd1) == 2) {
            int yMin = Math.min(yd1, yd2);
            int yMax = Math.max(yd1, yd2);

            // Passage horizontal : même ligne y, et cases de part et d'autre de la colonne xd1
            if (y1 == y2 && y1 >= yMin && y1 < yMax) {
                int xGauche = Math.min(x1, x2);
                int xDroite = Math.max(x1, x2);
                return xGauche == xd1 - 1 && xDroite == xd1;
            }
            return false;
        }

        return false;
    }
}
