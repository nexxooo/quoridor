import model.*;
import controller.Controller;
import views.Fin;
import views.Jeu;
import views.Menu;
import views.Parametre;


public class Main {

    public static void main(String[] args) {

            Controller controller = new Controller();
            Menu menu = new Menu(controller);
            //menu.setVisible(true);
            Parametre p = new Parametre(controller);
            //p.setVisible(true);
            Jeu j = new Jeu(controller);
            j.placerPion(0,0,"pion_jaune.png");
            //j.setVisible(true);
            Fin fin = new Fin(controller);
            fin.setVisible(true);

    }
}
