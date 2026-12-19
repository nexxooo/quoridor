# Mode d'emploi — Projet Quoridor (A31)

Ce document explique comment installer, compiler, lancer l'application **Quoridor** (modes Classique et Pac-Man) ainsi que ses tests unitaires **JUnit 5**.

---

## 1. Prérequis

- **Java Development Kit (JDK)** : version **17 ou supérieure** (développé et testé avec OpenJDK 26).
- **Système graphique** (interface réalisée exclusivement en **Java Swing**, sans bibliothèque externe requise à l'exécution).
- **Git** (pour récupérer le dépôt et basculer sur la branche `rendu2`).

Vérifiez votre installation Java :

```bash
java -version
javac -version
```

---

## 2. Récupération du projet

Clonez le dépôt puis placez-vous sur la branche `rendu2` :

```bash
git clone <URL_DU_DEPOT>
cd coridor
git checkout rendu2
```

---

## 3. Compilation et lancement (ligne de commande)

Exécutez les commandes suivantes **depuis la racine du projet** (afin que les images du dossier `img/` soient chargées correctement) :

### Linux / macOS

```bash
mkdir -p out/production/coridor
javac -d out/production/coridor quoridor/Main.java quoridor/model/*.java quoridor/controller/*.java quoridor/views/*.java
java -cp out/production/coridor Main
```

### Windows (PowerShell / Invite de commandes)

```powershell
mkdir out\production\coridor
javac -d out\production\coridor quoridor\Main.java quoridor\model\*.java quoridor\controller\*.java quoridor\views\*.java
java -cp out\production\coridor Main
```

---

## 4. Lancement depuis IntelliJ IDEA

1. Ouvrez le dossier racine `coridor` dans **IntelliJ IDEA**.
2. Vérifiez que le dossier `quoridor/` est marqué comme **Sources Root** et `tests/` comme **Test Sources Root** (déjà configuré dans `.idea/coridor.iml`).
3. Vérifiez le SDK du projet dans **File → Project Structure → Project SDK** (JDK 17+).
4. Ouvrez `quoridor/Main.java` et lancez la méthode `main`.

---

## 5. Exécution des tests unitaires (JUnit 5)

Le projet inclut 14 fichiers de tests unitaires JUnit 5 (un fichier par classe du modèle et du contrôleur) dans `tests/`, avec le runner standalone dans `lib/junit-platform-console-standalone-1.11.4.jar` (portée `TEST` uniquement).

### En ligne de commande (Linux / macOS)

```bash
mkdir -p out/production/coridor out/test/coridor
javac -d out/production/coridor quoridor/Main.java quoridor/model/*.java quoridor/controller/*.java quoridor/views/*.java
javac -cp out/production/coridor:lib/junit-platform-console-standalone-1.11.4.jar -d out/test/coridor tests/model/*.java tests/controller/*.java
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute --class-path out/production/coridor:out/test/coridor --scan-class-path
```

> Sur Windows, remplacez `:` par `;` dans l'option `-cp`.
> Note : les tests de `ControllerTest` s'exécutent dans une session graphique et sont automatiquement ignorés en environnement sans écran (*headless*).

### Depuis IntelliJ IDEA

Faites un clic droit sur le dossier `tests/` puis **Run 'All Tests'**.

---

## 6. Prise en main rapide

1. **Menu principal** : choisissez **Mode Normal** (Quoridor Classique) ou **Mode Pac-Man**.
2. **Mode Classique** :
   - Choisissez la taille de la grille (**9×9** ou **11×11**), le nombre de joueurs (**2** ou **4**) et le nombre de murs (**8**, **10** ou **12** à 2 joueurs ; **5** par joueur à 4 joueurs).
   - À votre tour, cliquez sur une **case surlignée** pour déplacer votre pion (sauts et bifurcations gérés automatiquement) ou sur une **fente entre les cases** pour poser un mur (chevauchement, croisement et blocage total interdits).
   - Le premier joueur à atteindre la ligne opposée à son départ remporte la partie.
3. **Mode Pac-Man** :
   - La partie démarre sur un plateau **9×9** avec **6 murs fixes placés aléatoirement** (toujours connexes), **4 Super Pac-gommes**, **Pac-Man** (3 vies) et **4 Fantômes**.
   - **Pac-Man** se déplace de **2 cases** par tour (un clic par pas). Manger une Super Pac-gomme active le **Mode Super**, permettant d'éliminer un fantôme en allant sur sa case.
   - Chaque **Fantôme** actif se déplace d'**1 case** (ou **2 cases en Mode Frénétique** s'il voit Pac-Man en ligne droite sans mur entre eux) et ne peut pas stationner sur une Super Pac-gomme non mangée.
   - Si un fantôme attrape Pac-Man (hors Mode Super), Pac-Man perd 1 vie et les pions sont replacés au départ en conservant les Pac-gommes déjà mangées.
   - **Victoire** : Pac-Man gagne s'il mange les 4 Pac-gommes ; les Fantômes gagnent si Pac-Man n'a plus de vies.

---

## 7. Structure du projet

```text
coridor/
├── INSTALL.md            # Ce mode d'emploi
├── README.md             # Sujet et spécifications du projet
├── rapport_1.pdf         # Rapport de conception (rendu 1)
├── rapport_2.pdf         # Rapport final de conception (rendu 2)
├── img/                  # Sprites (pions, Pac-Man, fantômes, Pac-gommes, logo)
├── lib/                  # JUnit 5 Console Standalone (portée TEST uniquement)
├── quoridor/
│   ├── Main.java         # Point d'entrée
│   ├── Projet.puml       # Diagramme de classes UML (PlantUML strictuml)
│   ├── controller/       # Contrôleur MVC (Controller.java)
│   ├── model/            # Modèle métier (Plateau, Partie, ModeStrategy, Pacman, ...)
│   └── views/            # Vues Swing (Menu, Parametre, Jeu, Fin)
└── tests/
    ├── controller/       # Tests unitaires JUnit 5 du contrôleur
    └── model/            # Tests unitaires JUnit 5 (1 fichier par classe métier)
```
