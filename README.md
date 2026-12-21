<div align="center">

<img src="img/logo_pacman.png" alt="Logo Quoridor" width="420" />

# Quoridor — Édition Classique & Pac-Man

**Implémentation Java Swing du jeu de société Quoridor et de sa variante asymétrique Pac-Man, conçue selon une architecture MVC stricte et testée avec JUnit 5.**

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-212529?style=for-the-badge)
![Architecture](https://img.shields.io/badge/Architecture-MVC%20%7C%20Observer%20%7C%20Strategy-E54E27?style=for-the-badge)
![Tests](https://img.shields.io/badge/JUnit%205-70%20tests-2E7D32?style=for-the-badge&logo=junit5&logoColor=white)

[Aperçu de l'interface](#aperçu-de-linterface) •
[Fonctionnalités](#fonctionnalités) •
[Architecture](#architecture--conception) •
[Installation](#installation--lancement) •
[Tests](#tests-unitaires)

</div>

---

## Aperçu de l'interface

L'interface graphique est réalisée **100 % en Java Swing** (`GridBagLayout`, aucune bibliothèque externe et aucun dessin AWT/Canvas) avec un thème sombre inspiré de la palette arcade jaune et orange.

### Menu principal & Configuration

<table>
  <tr>
    <td align="center" width="50%">
      <img src="img/screenshots/menu.png" alt="Menu principal Quoridor" />
      <br /><sub><b>Menu principal</b> — Sélection entre Mode Normal et Mode Pac-Man</sub>
    </td>
    <td align="center" width="50%">
      <img src="img/screenshots/parametres.png" alt="Paramètres de partie" />
      <br /><sub><b>Écran de configuration</b> — Taille de grille, nombre de joueurs et murs</sub>
    </td>
  </tr>
</table>

### Mode Classique (2 & 4 joueurs)

<p align="center">
  <img src="img/screenshots/jeu_classique.png" alt="Plateau de jeu Mode Classique" width="850" />
  <br /><sub><b>Mode Classique (9×9)</b> — Surlignage en temps réel des déplacements valides, pose de murs entre les cases et suivi des murs/coups par joueur</sub>
</p>

### Mode Pac-Man (asymétrique)

<p align="center">
  <img src="img/screenshots/jeu_pacman.png" alt="Plateau de jeu Mode Pac-Man" width="850" />
  <br /><sub><b>Mode Pac-Man (9×9)</b> — 6 murs fixes connexes générés aléatoirement, 4 Super Pac-gommes, 4 Fantômes et panneau de suivi (vies, pas restants, statuts Super / Frénétique)</sub>
</p>

### Fin de partie

<p align="center">
  <img src="img/screenshots/fin_partie.png" alt="Écran de fin de partie" width="600" />
  <br /><sub><b>Écran de fin de partie</b> — Annonce du vainqueur, récapitulatif des scores Pac-Man / Fantômes et relance immédiate sans redémarrer l'application</sub>
</p>

---

## Fonctionnalités

### Mode Classique (2 et 4 joueurs)

- **Plateau paramétrable** : grille **9×9** (règles officielles) ou **11×11**.
- **Gestion des murs** : choix entre **8**, **10** ou **12 murs** par joueur à 2 joueurs ; **5 murs** par joueur à 4 joueurs.
- **Déplacements complets** :
  - Déplacement orthogonal d'une case sans franchir de mur.
  - **Saut face-à-face** par-dessus un pion adverse adjacent.
  - **Bifurcation latérale** (diagonale) si un mur ou le bord du plateau bloque l'arrière du pion sauté.
- **Validation stricte des murs** :
  - Interdiction de chevauchement et de croisement entre deux murs.
  - **Anti-blocage total par BFS** (*parcours en largeur*) garantissant qu'aucun joueur n'est jamais enfermé sans chemin vers sa ligne d'arrivée.
- **Fin de partie & Rejouer** : détection automatique dès qu'un joueur atteint le bord opposé à sa position de départ, puis possibilité de relancer immédiatement avec les mêmes paramètres.

### Mode Pac-Man (1 Pac-Man vs 4 Fantômes)

- **Plateau asymétrique 9×9** avec **6 murs fixes générés aléatoirement** et validés par **BFS** afin d'assurer la connexité complète du plateau.
- **Pac-Man (3 vies)** :
  - Se déplace de **2 cases par tour** (un clic par pas, virages autorisés).
  - Manger une des **4 Super Pac-gommes** active le **Mode Super**, permettant d'éliminer un fantôme en se déplaçant sur sa case.
- **4 Fantômes** (*Orange, Bleu, Rouge, Rose*) :
  - Se déplacent d'**1 case** par tour et ne peuvent pas stationner sur une Super Pac-gomme non mangée.
  - Passent automatiquement en **Mode Frénétique (2 cases)** s'ils ont Pac-Man en ligne droite sans mur entre eux.
  - Les fantômes éliminés sont retirés du plateau et leur tour est automatiquement sauté.
- **Collisions & Victoire** :
  - Si un fantôme attrape Pac-Man hors Mode Super, Pac-Man perd 1 vie et les pions reviennent à leurs positions de départ tout en **conservant les Pac-gommes déjà mangées**.
  - **Pac-Man gagne** s'il mange les 4 Pac-gommes ; **les Fantômes gagnent** si Pac-Man tombe à 0 vie.

---

## Architecture & Conception

Le projet applique rigoureusement les principes **SOLID** et **GRASP** ainsi qu'une architecture **MVC stricte** :

- **`model`** : encapsule l'intégralité de la logique métier (`Partie`, `Plateau`, `PlateauPacman`, `Pion`, `Pacman`, `Fantome`, `Mur`, `PacGomme`, `Joueur`, `Coordonnees`). Ne dépend **d'aucune classe Swing ou du contrôleur**.
- **`views`** : fenêtres Swing (`Menu`, `Parametre`, `Jeu`, `Fin`) construites uniquement avec `GridBagLayout`. Les vues n'importent **aucune classe métier** (hormis l'interface `Observer`) et n'échangent que des types primitifs (`int`, `boolean`, `String`) avec le contrôleur.
- **`controller`** : orchestre la navigation entre écrans, instancie les parties, traduit les clics utilisateur en actions modèle et fournit à la vue les données formatées.

### Patrons de conception utilisés

| Patron | Participants | Problème résolu |
| :--- | :--- | :--- |
| **Observer** | `Observer`, `Plateau` (sujet), `Jeu` (observateur) | Mettre à jour automatiquement l'affichage des pions (`updatePions`) et des murs (`updateMurs`) sans coupler le modèle à Java Swing. |
| **Strategy** | `ModeStrategy`, `ModeClassique`, `ModePacman`, `Partie` | Isoler les règles propres à chaque mode de jeu dans des stratégies **sans état** (*stateless*) et supporter les tours simples comme multi-pas sans conditionnelles dans `Partie`. |
| **Polymorphisme** | `Plateau` / `PlateauPacman`, `Pion` / `Pacman` / `Fantome` | Spécialiser les règles de déplacement, de fin de tour et de collision sans aucun `instanceof` dans toute la base de code. |

### Diagramme de classes UML

<p align="center">
  <img src="img/uml.png" alt="Diagramme de classes UML du projet Quoridor" />
</p>

> Source PlantUML (`strictuml`) disponible dans [quoridor/Projet.puml](quoridor/Projet.puml).

---

## Installation & Lancement

### Prérequis

- **JDK 17 ou supérieur** (développé et testé sous OpenJDK 26)
- Environnement graphique (Java Swing inclus dans le JDK standard — aucune dépendance externe)

### Compiler et lancer (Linux / macOS)

```bash
git clone https://github.com/nexxooo/quoridor.git
cd quoridor
mkdir -p out/production/coridor
javac -d out/production/coridor quoridor/Main.java quoridor/model/*.java quoridor/controller/*.java quoridor/views/*.java
java -cp out/production/coridor Main
```

### Compiler et lancer (Windows — PowerShell / CMD)

```powershell
git clone https://github.com/nexxooo/quoridor.git
cd quoridor
mkdir out\production\coridor
javac -d out\production\coridor quoridor\Main.java quoridor\model\*.java quoridor\controller\*.java quoridor\views\*.java
java -cp out\production\coridor Main
```

> Pour l'importation dans **IntelliJ IDEA** et le guide détaillé, consultez [INSTALL.md](INSTALL.md).

---

## Tests unitaires

Le projet embarque **14 classes de tests JUnit 5** (**70 tests unitaires**) couvrant l'ensemble des classes de `model/` et `controller/` : géométrie des murs, sauts et bifurcations, anti-blocage BFS, génération connexe des murs Pac-Man, ligne de mire frénétique, Mode Super, réinitialisation de manche et conditions de victoire.

```bash
mkdir -p out/production/coridor out/test/coridor
javac -d out/production/coridor quoridor/Main.java quoridor/model/*.java quoridor/controller/*.java quoridor/views/*.java
javac -cp out/production/coridor:lib/junit-platform-console-standalone-1.11.4.jar -d out/test/coridor tests/model/*.java tests/controller/*.java
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute --class-path out/production/coridor:out/test/coridor --scan-class-path
```

*(Sur Windows, remplacez `:` par `;` dans `-cp` / `--class-path`.)*

---

## Structure du projet

```text
quoridor/
├── README.md                  # Présentation du projet
├── INSTALL.md                 # Guide d'installation et de prise en main
├── reglesDuJeu/               # Règles officielles Quoridor & Quoridor Pac-Man (PDF)
├── img/
│   ├── screenshots/           # Captures d'écran de l'interface Swing
│   ├── uml.png                # Diagramme de classes UML
│   └── *.png                  # Sprites (pions, Pac-Man, fantômes, Pac-gommes, logo)
├── lib/                       # Runner JUnit 5 Console Standalone (portée TEST)
├── quoridor/
│   ├── Main.java              # Point d'entrée de l'application
│   ├── Projet.puml            # Diagramme UML (PlantUML strictuml)
│   ├── controller/            # Contrôleur MVC (Controller.java)
│   ├── model/                 # Modèle métier (Plateau, Partie, ModeStrategy, Pacman, ...)
│   └── views/                 # Vues Java Swing (Menu, Parametre, Jeu, Fin)
└── tests/
    ├── controller/            # Tests unitaires du contrôleur
    └── model/                 # Tests unitaires du modèle (1 fichier par classe)
```

---

## Auteurs

Projet réalisé en binôme dans le cadre du module **A31 — Conception Orientée Objet** (BUT Informatique, IUT Robert Schuman) :

- **Fabio Longo** — [@nexxooo](https://github.com/nexxooo)
- **Ethan Soobrayen**
