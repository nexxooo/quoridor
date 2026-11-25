import model.*;
import controller.Controller;
import views.*;

import java.lang.management.PlatformLoggingMXBean;

public class Main {
    public static void main( String[] args ) {
        // TESTS
        Coordonnees c = new Coordonnees(1, 2);
        Coordonnees c2 = new Coordonnees(3, 4);

        Mur m = new Mur(c, c2);
        PlateauPacman p = new PlateauPacman(9);
        p.ajouterMur(m);
        System.out.println(p.getListeMurs());

    }
}
