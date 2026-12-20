# Installation et lancement

## Prérequis

- **JDK 21** ou supérieur (le projet n'utilise aucune bibliothèque externe : Swing/AWT du JDK suffisent,
  et les tests utilisent un petit outil fait maison, sans JUnit).

## Avec IntelliJ IDEA (recommandé)

1. Ouvrir le dossier `A31_QUORIDOR` (ou directement `A31_QUORIDOR/QUORIDOR`) dans IntelliJ IDEA.
2. Vérifier que le SDK du projet est un JDK 21 (`File > Project Structure > Project`).
3. **Lancer le jeu** : exécuter la classe `quoridor.Main` (clic droit sur `Main.java` → `Run 'Main.main()'`).
4. **Lancer les tests** : exécuter la classe `quoridor.tests.LancerTests`
   (dossier `QUORIDOR/test`, marqué comme dossier de tests).

## En ligne de commande

Depuis le dossier `QUORIDOR` :

```bash
# Compiler le jeu et les tests, puis copier les images à côté des classes
find src test -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
cp -r src/quoridor/view/images out/quoridor/view/

# Lancer le jeu
java -cp out quoridor.Main

# Lancer les tests (affiche le bilan, code de retour 1 en cas d'échec)
java -cp out quoridor.tests.LancerTests
```

Sous Windows, ces commandes fonctionnent telles quelles dans **Git Bash** (sinon, passer par IntelliJ).

## Utilisation

1. **Menu principal** : "Nouvelle partie" ouvre l'écran de paramètres.
2. **Écran de paramètres** :
   - mode (Classique / Pac-Man) et taille du plateau (9x9 ou 11x11) ;
   - mode classique : nombre de joueurs (2 ou 4), nombre de murs (8, 10 ou 12), jouer contre l'ordinateur
     (2 joueurs uniquement) et son niveau : *Facile* (au hasard), *Moyen* (va vers l'avant),
     *Imitation* (reproduit vos choix mur / déplacement), *Difficile* (plus court chemin et meilleur mur) ;
   - mode Pac-Man : qui est joué par l'ordinateur (Pac-Man, les fantômes, les deux ou aucun).
3. **Mode Pac-Man uniquement** : l'écran de placement des 6 murs propose le placement des règles,
   un placement aléatoire, ou un placement manuel (cliquer entre deux cases pour ajouter un mur,
   cliquer sur un mur pour l'enlever). "Démarrer la partie" s'active quand les 6 murs sont placés.
4. **Écran de jeu** :
   - les cases où le pion actif peut aller sont marquées d'un **point vert** : cliquer dessus pour s'y déplacer ;
   - en mode classique, passer la souris entre deux cases montre un **aperçu du mur**
     (vert = possible, rouge = interdit) : cliquer pour le poser ;
   - le profil du joueur dont c'est le tour est entouré, et son pion a un anneau doré ;
   - le dernier coup reste visible : point gris sur la case quittée, dernier mur teinté en orange ;
   - en laissant la souris sur un mur rouge, une info-bulle explique pourquoi il est interdit ;
   - l'ordinateur joue tout seul après un court délai ;
   - en mode Pac-Man, pendant le bonus de Pac-Man, les fantômes s'affichent "faibles" : il peut les manger.
5. **Fin de partie** : le vainqueur est annoncé (avec les scores en mode Pac-Man) ;
   on peut rejouer avec les mêmes paramètres, changer les paramètres ou revenir au menu.

## Changer l'apparence

Les images (pions, fantômes, Pac-Man, pac-gomme, mur, point gris) sont dans
`QUORIDOR/src/quoridor/view/images`. Pour en changer une, remplacer le fichier (même nom) ;
une taille d'environ 160 x 160 pixels donne un bon rendu. Si une image manque, le jeu affiche
un rond de couleur à la place et l'indique dans la console.

Toutes les couleurs, polices, tailles, la disposition et les noms des images sont regroupés dans
`QUORIDOR/src/quoridor/view/Theme.java`. Par exemple :

- `IMAGES_PIONS`, `IMAGES_FANTOMES`, `IMAGE_PACMAN`... : fichier utilisé pour chaque pion ;
- `TAILLE_PION` : part de la case occupée par un pion ;
- `PLATEAU_CASE`, `PLATEAU_RAINURE`, `COULEURS_JOUEURS` : couleurs du plateau classique et des profils ;
- `PACMAN_CASE`, `PACMAN_MUR`, `COULEURS_FANTOMES` : couleurs du mode Pac-Man ;
- `POLICE_TITRE`, `POLICE_TEXTE`... : polices ;
- `POSITION_PANNEAU_INFOS` (`BorderLayout.EAST` ou `BorderLayout.WEST`) : côté de la colonne d'informations ;
- `LARGEUR_FENETRE`, `HAUTEUR_FENETRE`, `RATIO_EPAISSEUR_MUR`... : dimensions.

Le plateau s'adapte tout seul à la taille de la fenêtre.

## Limites connues

Voir le rapport de conception (`Rendus/Rendu 2 - Rapport de Conception.md`), section
"Limites et simplifications assumées".
