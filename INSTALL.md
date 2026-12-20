# Installation et lancement — Quoridor

## Prérequis

- **JDK 21** ou supérieur (le projet n'utilise aucune bibliothèque externe : Swing/AWT du JDK suffisent).

## Avec IntelliJ IDEA (recommandé)

1. Ouvrir le dossier `A31_QUORIDOR` (ou directement `A31_QUORIDOR/QUORIDOR`) dans IntelliJ IDEA.
2. Vérifier que le SDK du projet est un JDK 21 (`File > Project Structure > Project`).
3. Exécuter la classe `quoridor.Main` (clic droit sur `Main.java` → `Run 'Main.main()'`).

## En ligne de commande

Depuis le dossier `QUORIDOR` :

```bash
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out quoridor.Main
```

## Utilisation

1. **Menu principal** : "Lancer une partie" ouvre l'écran de paramètres.
2. **Écran de paramètres** : choisir le mode (Classique / Pac-Man), la taille du plateau (9 ou 11),
   le nombre de joueurs et de murs, et éventuellement jouer contre l'ordinateur (mode classique,
   2 joueurs uniquement). Cliquer sur "Jouer".
3. **Mode Pac-Man uniquement** : un écran de placement des murs s'affiche avant la partie
   (placement fixe par défaut, bouton pour en tirer un nouveau au hasard).
4. **Écran de jeu** :
   - cliquer sur une case libre pour y déplacer le pion actif,
   - cliquer sur un emplacement de mur (l'interstice entre deux cases) pour y poser un mur.
   - le tour de l'ordinateur se joue automatiquement après un court délai.
5. **Fin de partie** : le vainqueur est annoncé, avec un bouton pour recommencer une partie
   (mêmes paramètres) ou revenir au menu.

## Limites connues

Voir le rapport de conception (`Rendus/Rendu 2 - Rapport de Conception.md`), section
"Limites et simplifications assumées".
