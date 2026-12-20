# Rapport de conception – Quoridor (rendu 2)

Nathan WEISS + Kadir EKICI --> TP4\
12-20-2026

## Introduction

Ce rapport complète le rapport du rendu 1 : il explique ce qui a changé depuis, pourquoi, et les
limites assumées du résultat final. L'application couvre désormais l'intégralité du cahier des
charges (C1-C6, D1, E1-E3, F1-F6, G1-G4), avec les simplifications documentées en fin de rapport.

Le diagramme de classes (`QUORIDOR/Diagramme.puml`, identique à `quoridor.puml` à la racine) a été
mis à jour pour représenter l'intégralité de l'application et rester cohérent avec le code.

## Ce qui a changé depuis le rendu 1

### Un bug de fond corrigé en premier : `Sommet` sans `equals`/`hashCode`

`Sommet` était utilisé comme clé de `Map` et dans des `List.contains()` partout dans `Graphe` et
`Plateau`, mais ne redéfinissait pas `equals`/`hashCode`. Deux `Sommet` représentant la même case
(créés séparément, par exemple via `Plateau.sommet(l, c)`) n'étaient donc jamais égaux entre eux.
Ce bug aurait cassé silencieusement tout le moteur (poser un mur, vérifier un chemin, déplacer un
pion...). Il a été corrigé avant tout le reste, en se basant sur l'identifiant de case.

### `Joueur` : la case de victoire devient un paramètre, pas un calcul interne

Au rendu 1, `Joueur` essayait de calculer lui-même ses cases de victoire
(`trouverSommetsVictoire()`), sans connaître ni la taille du plateau ni son côté de départ — ce
n'était pas calculable à cet endroit. `JoueurHumain`/`JoueurOrdinateur` recevaient déjà un
paramètre `victoire` dans leur constructeur, mais il n'était pas transmis à `Joueur`. Nous avons
fait de ce paramètre la seule source de vérité : c'est désormais `PartieQuoridor` (ou
`PartiePacman`) qui calcule les cases de victoire selon la position de départ, et les transmet au
constructeur. `Joueur` a aussi gagné deux compteurs nécessaires à l'écran principal (G3) :
`m_nbDeplacements` et `m_nbMursPoses` (déduit de `nbMursInitial - nbMurs`).

### `Partie` : un moteur de tours générique, avec les règles officielles de déplacement

- **Saut par-dessus un adversaire (C4 niveau 3)** : `destinationsPossibles(Joueur)` calcule, à
  partir du graphe, les cases accessibles en ligne droite, puis — si la case voisine est occupée —
  tente le saut en ligne droite derrière l'adversaire, et sinon propose les sauts en diagonale
  (règle officielle du Quoridor). Cette méthode est volontairement publique : les stratégies de
  l'ordinateur l'utilisent aussi.
- **Mur qui bloquerait un adversaire (C3 niveau 3)** : `poserMur` passe à `Plateau.poserMur` un
  prédicat `tousOntUnChemin` qui vérifie, avec `Graphe.existeChemin`, que chaque joueur garde un
  chemin vers une de ses cases de victoire ; sinon le mur est refusé et le graphe est restauré.
- **Le tour de l'ordinateur (évolution annoncée au rendu 1)** : plutôt que de l'enchaîner
  automatiquement dans `terminerTour()`, c'est le contrôleur qui observe `joueurActifChange` et
  déclenche `Partie.jouerTourOrdinateur()` après un court délai (`javax.swing.Timer`, 600 ms). Cela
  répond à l'exigence d'ergonomie de G3 (voir le joueur humain doit comprendre qu'un coup a été
  joué) sans faire dépendre le modèle de Swing.

### `PartieQuoridor` : généralisation à 2 et 4 joueurs (D1)

Les positions de départ et les cases de victoire sont calculées à partir d'un "côté" (0=haut,
1=bas, 2=gauche, 3=droite). Le même code crée donc indifféremment une partie à 2 joueurs (haut/bas)
ou à 4 joueurs (les 4 côtés), ce qui répond à D1 sans dupliquer la logique.

### `PartiePacman` : Pacman et les fantômes réutilisent le modèle `Joueur`

Choix de conception important : plutôt que de donner à `PartiePacman` des champs ad hoc pour la
position de Pacman et des fantômes (comme esquissé au rendu 1), **Pacman est un `JoueurHumain` et
chaque fantôme un `JoueurOrdinateur`**, tous dans la même liste `m_joueurs` que le mode classique.
Cela permet de réutiliser tel quel le moteur de tours de `Partie` (`terminerTour`,
`jouerTourOrdinateur`, les observateurs...) au lieu d'en réécrire un second pour ce mode.

Conséquences de ce choix :

- `PartiePacman.destinationsPossibles` est redéfinie pour un déplacement à plusieurs cases (2 pour
  Pacman, 3 si la case visée contient une Pac-gomme — F2 ; 1 pour un fantôme, 2 s'il a Pacman en
  ligne de mire — F3), calculé par un parcours en largeur borné dans le graphe.
- Les collisions Pacman/fantôme sont détectées une seule fois par tour, dans `actionsFinDeTour()`,
  en comparant simplement les positions. **Simplification assumée** : à la collision, le fantôme
  est éliminé (F4 niveau 1) *et* Pacman perd une vie (F5 niveau 1) en même temps, plutôt que de
  distinguer "Pacman saute par-dessus un fantôme" (mangé) de "Pacman marche dessus" (vie perdue) —
  cette distinction n'était pas assez précisée dans les règles pour être implémentée avec
  certitude dans le temps imparti.
- F1 (murs fixes/aléatoires) est géré à la construction de `PartiePacman` (paramètre
  `mursAleatoires`). L'écran de placement (G2) construit un aperçu via
  `QuoridorController.creerApercuPacman(...)`, qui ne devient la partie réellement jouée qu'au clic
  sur "Démarrer la partie" (`demarrerPartiePacman`).

### Les stratégies de l'ordinateur : une hiérarchie qui suit les niveaux du sujet

`StrategieAleatoire` (niveau 1 de E1/E2/E3) ⟶ `StrategieVersAvant` (niveau 2 de E3, en hérite) ⟶
`StrategiePlusCourtChemin` (niveau 3 de E1/E2/E3, en hérite). Chaque sous-classe ne redéfinit que ce
que son niveau ajoute, ce qui illustre directement le patron Stratégie annoncé au rendu 1 et évite
de dupliquer le tirage aléatoire des murs ou le calcul de distance vers la victoire.
`StrategieFantome` est séparée (IA des fantômes en Pacman, F3), car son objectif (se rapprocher de
Pacman) n'a pas de sens pour un joueur classique.

### La vue : un écran de jeu générique, deux écrans supplémentaires

`EcranDeJeu` dessine désormais tout le plateau (grille, murs, panneau d'informations des joueurs)
et convertit les clics souris en case ou en emplacement de mur ; les sous-classes
(`EcranQuoridor`/`EcranPacman`) ne font plus que dessiner les pions (et, pour Pacman, les
Pac-gommes et le score). Deux écrans ont été ajoutés pour compléter G1-G4 :

- `EcranPlacementMurs` (G2, mode Pacman uniquement) : aperçu des murs, bouton pour en tirer un
  nouveau jeu aléatoire, bouton pour démarrer.
- `EcranFinDePartie` (G4) : annonce du vainqueur (+ scores en mode Pacman), boutons "Recommencer"
  et "Retour au menu".

`QuoridorController` implémente lui-même `QuoridorObserver` (en plus de l'écran de jeu) pour
orchestrer l'enchaînement des écrans et le délai avant le coup de l'ordinateur, sans faire dépendre
le modèle de Swing — le modèle ne connaît toujours que l'interface `QuoridorObserver`.

## Limites et simplifications assumées

- **F1 niveau 3** (placement manuel des murs en mode Pacman) n'est pas implémenté : seuls les
  niveaux 1 (fixe) et 2 (aléatoire) sont proposés sur l'écran de placement. Une interface de
  glisser-déposer aurait demandé plus de temps que ce qui restait avant le rendu.
- **E1 niveau 2** ("reproduire le choix du joueur humain") n'a pas été implémenté : il aurait fallu
  mémoriser l'historique des coups humains, ce qui n'apportait pas grand-chose par rapport au
  niveau 3 (stratégie non aléatoire) que nous avons préféré développer.
- Les règles précises du mode Pacman (portée exacte des déplacements, comportement exact à la
  collision avec un fantôme) n'étant pas toutes détaillées dans le sujet dont nous disposions, nous
  avons fait des choix d'interprétation raisonnables et cohérents entre eux, documentés ci-dessus,
  plutôt que de laisser des cas ambigus non gérés.
- La vérification du moteur (déplacements, sauts, pose de murs, fin de partie, IA, 4 joueurs, mode
  Pacman) a été faite avec des scénarios de test exécutés localement pendant le développement ; ces
  scénarios n'ont pas été intégrés au dépôt car ce n'était pas demandé, mais la démarche (et les
  résultats) peuvent être détaillés à l'oral si besoin.
