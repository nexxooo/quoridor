package views;
import controller.Controller;

import java.awt.*;
import java.io.File;
import javax.swing.*;


public class Parametre extends JFrame {
    private final Color FOND_SOMBRE = new Color(33, 37, 41);
    private final Color JAUNE_LOGO = new Color(249, 214, 2);
    private final Color ORANGE_LOGO = new Color(229, 78, 39);

    private JRadioButton taille1;
    private JRadioButton taille2;
    private ButtonGroup grp1;

    private JRadioButton nbjoueur1;
    private JRadioButton nbjoueur2;
    private ButtonGroup grp2;

    private JRadioButton nbmur1;
    private JRadioButton nbmur2;
    private JRadioButton nbmur3;
    private ButtonGroup grp3;

    private JButton valider;


    private Controller controller;

    public Parametre(Controller controller) {
        this.controller = controller;
        setTitle("Parametre");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(FOND_SOMBRE);
        GridBagConstraints gbc = new GridBagConstraints();

        taille1 = new JRadioButton("9x9");
        taille2 = new JRadioButton("11x11");
        grp1 = new ButtonGroup();
        grp1.add(taille1);
        grp1.add(taille2);
        panel.add(taille1, gbc);

        nbjoueur1 = new JRadioButton("2 joueurs");
        nbjoueur2 = new JRadioButton("4 joueurs");
        grp2 = new ButtonGroup();
        grp2.add(nbjoueur1);
        grp2.add(nbjoueur2);
        panel.add(nbjoueur1, gbc);

        nbmur1 = new JRadioButton("8");
        nbmur2 = new JRadioButton("10");
        nbmur3 = new JRadioButton("12");
        grp3 = new ButtonGroup();
        grp3.add(nbmur1);
        grp3.add(nbmur2);
        grp3.add(nbmur3);
        panel.add(nbmur1, gbc);

        valider = new JButton("Valider");
        valider.addActionListener(e->{
            //TODO: appeler initpartie
        });
        valider.setBackground(JAUNE_LOGO);
        valider.setBorder(BorderFactory.createLineBorder(ORANGE_LOGO, 4));
        panel.add(valider, gbc);


        setContentPane(panel);
    }
}
