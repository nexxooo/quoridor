package model;

import java.util.List;

public class Partie {
    private Plateau plateau;
    private List<Joueur> joueurs;
    private ModeStrategy strategy;
    private int indexJoueurActif;
    private boolean partieFinie;

    // Constructeur
    public Partie(Plateau plateau, List<Joueur> joueurs, ModeStrategy strategy) {
        this.plateau = plateau;
        this.joueurs = joueurs;
        this.strategy = strategy;
        this.indexJoueurActif = 0;
        this.partieFinie = false;
        if (this.strategy != null && this.plateau != null) {
            this.strategy.initialiserPartie(this.plateau);
            Joueur actif = getJoueurActif();
            if (actif != null && actif.getPion() != null) {
                this.strategy.preparerTour(this.plateau, actif.getPion());
            }
        }
    }

    public boolean deplacerPion(Coordonnees cible) {
        Joueur joueurActif = getJoueurActif();
        if (partieFinie || strategy == null || plateau == null || joueurActif == null || joueurActif.getPion() == null) {
            return false;
        }

        Boolean valide = strategy.deplacerPion(plateau, joueurActif.getPion(), cible);
        if (Boolean.TRUE.equals(valide)) {
            joueurActif.deplacerPion(cible);
            strategy.apresDeplacement(plateau, joueurActif.getPion(), joueurs);
            if (estFini()) {
                setPartieFinie();
            } else if (strategy.doitRevenirAuPremierJoueur()) {
                revenirAuPremierJoueur();
            } else if (strategy.getPasRestants() <= 0
                    || joueurActif.getPion().estElimine()
                    || joueurActif.getPion().getDeplacementsValides(plateau).isEmpty()) {
                strategy.finirTour(plateau, joueurActif.getPion());
                passerAuJoueurSuivant();
            }
            plateau.notifyObserversPions();
            return true;
        }
        return false;
    }

    private void revenirAuPremierJoueur() {
        if (joueurs == null || joueurs.isEmpty()) {
            return;
        }
        this.indexJoueurActif = 0;
        Joueur premier = joueurs.get(0);
        if (strategy != null && plateau != null && premier != null && premier.getPion() != null) {
            strategy.preparerTour(plateau, premier.getPion());
        }
    }

    public void passerAuJoueurSuivant() {
        if (joueurs == null || joueurs.isEmpty()) {
            return;
        }
        int essais = 0;
        do {
            indexJoueurActif = (indexJoueurActif + 1) % joueurs.size();
            essais++;
            Joueur candidat = joueurs.get(indexJoueurActif);
            if (candidat != null && candidat.getPion() != null && !candidat.getPion().estElimine()) {
                if (strategy != null && plateau != null) {
                    strategy.preparerTour(plateau, candidat.getPion());
                }
                if (plateau == null || !candidat.getPion().getDeplacementsValides(plateau).isEmpty()) {
                    return;
                }
                if (strategy != null) {
                    strategy.finirTour(plateau, candidat.getPion());
                }
            }
        } while (essais < joueurs.size());
    }

    public boolean placerMur(Coordonnees debut, Coordonnees fin) {
        Joueur joueurActif = getJoueurActif();
        if (partieFinie || strategy == null || plateau == null || joueurActif == null || joueurActif.getNombreMursRestants() <= 0) {
            return false;
        }

        Boolean valide = strategy.placerMur(plateau, joueurActif.getPion(), debut, fin);
        if (Boolean.TRUE.equals(valide)) {
            Mur mur = joueurActif.placerMur(debut, fin);
            if (mur == null) {
                return false;
            }
            plateau.ajouterMur(mur);
            if (estFini()) {
                setPartieFinie();
            } else {
                passerAuJoueurSuivant();
            }
            plateau.notifyObserversPions();
            return true;
        }
        return false;
    }

    public boolean estFini() {
        if (strategy == null) {
            return false;
        }
        // les conditions de fins sont différentes en fonction du mode
        return Boolean.TRUE.equals(strategy.estFini(plateau, joueurs));
    }

    public boolean isPartieFinie() {
        return partieFinie;
    }

    public void setPartieFinie() {
        partieFinie = true;
    }

    public Joueur getVainqueur() {
        if (!partieFinie) {
            return null;
        }
        return getJoueurActif();
    }

    public String getNomVainqueur() {
        if (!partieFinie || strategy == null) {
            return "";
        }
        return strategy.getNomVainqueur(plateau, joueurs, getJoueurActif());
    }

    public int getPasRestants() {
        return (strategy != null) ? strategy.getPasRestants() : 0;
    }

    public ModeStrategy getStrategy() {
        return strategy;
    }

    public void switchStrategy(ModeStrategy strategy) {
        this.strategy = strategy;
        if (this.strategy != null && this.plateau != null) {
            this.strategy.initialiserPartie(this.plateau);
            Joueur actif = getJoueurActif();
            if (actif != null && actif.getPion() != null) {
                this.strategy.preparerTour(this.plateau, actif.getPion());
            }
        }
    }

    public Joueur getJoueurActif() {
        if (joueurs == null || joueurs.isEmpty()) {
            return null;
        }
        return joueurs.get(indexJoueurActif);
    }

    public Plateau getPlateau() {
        return plateau;
    }

    public List<Joueur> getJoueurs() {
        return joueurs;
    }
}
