# Rapport de conception 2

Nathan WEISS + Kadir EKICI --> TP4\
12-20-2026

## Introduction

Ce rapport complète le rapport du rendu 1 : il explique ce qui a changé depuis, pourquoi, et les
limites assumées du résultat final. L'application couvre l'intégralité du cahier des charges
(C1-C6, D1, E1-E3, F1-F6, G1-G4), avec les simplifications documentées en fin de rapport.

Le diagramme de classes (`QUORIDOR/Diagramme.puml`, identique à `quoridor.puml` à la racine) a été
mis à jour pour représenter l'intégralité de l'application et rester cohérent avec le code. Il suit
l'aide-mémoire PlantUML/UML du module : `strictuml`, attributs uniquement de types UML
(Boolean/Integer/Real/String), les autres sous forme de relations avec multiplicité, visibilité et
verbe, et les classes Swing (JFrame, JPanel...) ne sont pas représentées pour garder le schéma lisible.

## Ce qui a changé depuis le rendu 1

### Un bug de fond corrigé en premier : `Sommet` sans `equals`/`hashCode`

`Sommet` était utilisé comme clé de `Map` et dans des `List.contains()` partout dans `Graphe` et
`Plateau`, mais ne redéfinissait pas `equals`/`hashCode`. Deux `Sommet` représentant la même case
(créés séparément, par exemple via `Plateau.sommet(l, c)`) n'étaient donc jamais égaux entre eux.
Ce bug aurait cassé silencieusement tout le moteur (poser un mur, vérifier un chemin, déplacer un
pion...). Il a été corrigé avant tout le reste, en se basant sur l'identifiant de case.
`Arete` avait le même défaut (un `equals` sans `hashCode`) : il a aussi été corrigé.

### Le graphe sert à tout

Nous avons gardé l'idée centrale du rendu 1 (le plateau est un graphe, poser un mur = supprimer deux
arêtes) et ajouté à `Graphe` trois méthodes simples qui évitent de dupliquer des parcours ailleurs :

- `plusCourtCheminVersListe` / `distanceVersListe` : un seul parcours en largeur vers la case la plus
  proche d'une liste (au lieu d'un parcours par case de victoire). Sert à la règle "ne pas enfermer un
  joueur" et à toutes les IA ;
- `estConnexe` : vérifie qu'aucune zone n'est fermée (murs du mode Pac-Man).

`Plateau` a gagné `retirerMur` : l'ordinateur peut ainsi *essayer* un mur sur le vrai plateau, mesurer
l'effet avec le graphe, puis l'enlever ; et le placement manuel du mode Pac-Man peut enlever un mur.

### `Joueur` : la case de victoire devient un paramètre, pas un calcul interne

Au rendu 1, `Joueur` essayait de calculer lui-même ses cases de victoire
(`trouverSommetsVictoire()`), sans connaître ni la taille du plateau ni son côté de départ, ce
n'était pas calculable à cet endroit. C'est désormais `PartieQuoridor` (ou `PartiePacman`) qui calcule
les cases de victoire selon la position de départ, et les transmet au constructeur. `Joueur` a aussi
gagné les compteurs nécessaires à l'écran principal (G3) : `m_nbDeplacements` et `getNbMursPoses()`.
`estOrdinateur()` est maintenant une méthode abstraite de `Joueur` (le reste du code n'a plus besoin de
tester `instanceof JoueurOrdinateur`), et `replacer()` remet un pion au départ sans compter de déplacement.

### `Partie` : un moteur de tours générique, avec les règles officielles

- **Saut par-dessus un adversaire (C4 niveau 3)** : `destinationsPossibles(Joueur)` calcule, à
  partir du graphe, les cases accessibles, puis, si la case voisine est occupée, tente le saut en
  ligne droite, et sinon propose les sauts en diagonale (règle officielle). Cette méthode est publique :
  la vue l'utilise pour afficher les cases jouables et les stratégies de l'ordinateur aussi.
- **Mur qui bloquerait un adversaire (C3 niveau 3)** : `poserMur` passe à `Plateau.poserMur` le
  prédicat `tousOntUnChemin`, qui vérifie avec le graphe que chaque joueur garde un chemin vers une de
  ses cases de victoire ; sinon le mur est refusé et le graphe est restauré.
- **Messages d'erreur** : `raisonDeplacementImpossible` et `raisonMurImpossible` renvoient `null` si le
  coup est permis, sinon une phrase qui explique pourquoi. `deplacerPion`/`poserMur` s'en servent, et la
  vue l'utilise pour colorer l'aperçu d'un mur (vert / rouge) et afficher la raison en info-bulle.
  Nous avons préféré ce choix à des exceptions : un coup refusé est un cas normal du jeu, pas une erreur.
- **Le tour de l'ordinateur** : c'est le contrôleur qui observe `joueurActifChange` et déclenche
  `Partie.jouerTourOrdinateur()` après un court délai (`javax.swing.Timer`, 600 ms), pour que le joueur
  humain voie ce qui se passe (G3) sans faire dépendre le modèle de Swing. Sécurité : si la stratégie
  n'a rien pu jouer, `jouerTourOrdinateur` appelle `passerTour()`, la partie ne peut donc pas rester bloquée.
- **Patron de méthode étendu** : `terminerTour()` appelle maintenant aussi `indiceJoueurSuivant()`.
  Par défaut c'est le joueur suivant ; `PartiePacman` la redéfinit (bonus de Pac-Man, fantômes mangés).

### `PartieQuoridor` : 2 et 4 joueurs (D1), un ordinateur par niveau

Les positions de départ et les cases de victoire sont calculées à partir d'un "côté" (0=haut,
1=bas, 2=gauche, 3=droite) : le même code crée une partie à 2 ou à 4 joueurs. Le niveau choisi dans les
paramètres (`Parametres.NiveauOrdinateur`) donne la stratégie de l'ordinateur (`creerStrategie`).

### `PartiePacman` : les règles du livret, avec le même modèle `Joueur`

Pac-Man et les 4 fantômes sont des `Joueur` dans la même liste `m_joueurs` que le mode classique ;
chacun peut être un `JoueurHumain` ou un `JoueurOrdinateur` selon les paramètres. Le moteur de tours de
`Partie` est donc réutilisé tel quel. Nous avons suivi le livret de règles (`reglesDuJeu/`) :

- **Mise en place (F1)** : celle de la figure A (Pac-Man au centre, un fantôme au milieu de chaque bord,
  4 pac-gommes près des coins, 6 murs), recentrée sur un plateau 11x11. `placerMursAleatoires()` tire
  6 murs au hasard ; `viderMurs()`, `poserMurInitial()` et `retirerMurInitial()` servent au placement
  manuel. Un mur qui fermerait une partie du plateau est refusé (`Graphe.estConnexe`).
- **Pac-Man (F2)** : il avance d'exactement 2 cases (il peut tourner) et s'arrête s'il passe sur une
  pac-gomme ; il la mange et rejoue aussitôt jusqu'à 3 cases. Pendant ce bonus, il peut manger un fantôme.
- **Fantômes (F3)** : 1 case, ou jusqu'à 2 s'ils voient Pac-Man en ligne droite (les murs bloquent la
  vue, pas les autres fantômes) ; ils ne peuvent pas s'arrêter sur une pac-gomme.
- **Fantôme mangé (F4)** : il est retiré du plateau jusqu'à la manche suivante (ses tours sont passés).
  Au rendu 1 nous le supprimions de la liste des joueurs, ce qui décalait l'ordre de jeu : nous gardons
  maintenant la liste intacte et notons seulement les fantômes mangés.
- **Pac-Man attrapé (F5 niveau 2)** : il perd une vie, tout le monde revient au départ (même les
  fantômes mangés), les pac-gommes déjà mangées ne reviennent pas, et Pac-Man rejoue en premier.
- **Fin (F6 niveau 2)** : Pac-Man gagne s'il mange les 4 pac-gommes, les fantômes s'il n'a plus de vie.

### Les stratégies de l'ordinateur : une hiérarchie qui suit les niveaux du sujet

| Niveau | Classe | Ce qu'elle fait |
| --- | --- | --- |
| Facile | `StrategieAleatoire` | E1, E2, E3 niveau 1 : pile ou face entre mur et déplacement, coup au hasard |
| Moyen | `StrategieVersAvant` | E3 niveau 2 : se rapproche du bord d'arrivée "à vol d'oiseau", sinon au hasard |
| Imitation | `StrategieImitation` | E1 niveau 2 : pose un mur si l'humain vient de poser un mur, sinon se déplace |
| Difficile | `StrategiePlusCourtChemin` | E1, E2, E3 niveau 3 : plus court chemin ; mur seulement si l'adversaire est en avance, en choisissant celui qui rallonge le plus son chemin |

Les stratégies ont leur propre package : l'interface `StrategieOrdinateur` est dans
`quoridor.model.strategie`, les niveaux du mode classique dans `quoridor.model.strategie.classique` et
les deux IA du mode Pac-Man dans `quoridor.model.strategie.pacman`.

Chaque classe hérite de la précédente et ne redéfinit que ce que son niveau ajoute (patron Stratégie
pour `JoueurOrdinateur`, héritage pour partager les petites méthodes de calcul). Pour le mode Pac-Man,
`StrategieFantome` fait chasser Pac-Man à deux fantômes et garder la pac-gomme visée par Pac-Man aux deux
autres ; `StrategiePacman` va vers la pac-gomme la plus proche en évitant les cases à côté d'un fantôme.
Sur 200 parties ordinateur contre ordinateur, Pac-Man en gagne environ un tiers, ce qui correspond à
l'esprit du livret (les fantômes sont avantagés).

### La vue : un thème unique et un plateau réutilisable

- **`Theme`** (package `view`) regroupe les noms des images, les couleurs, polices, tailles et la
  disposition, ainsi que des méthodes qui fabriquent les composants (`creerBouton`, `creerCarte`...) et
  chargent les images une seule fois (`Theme.image`). Aucun écran ne contient de couleur "en dur" :
  changer le style du jeu ne demande de modifier que cette classe.
- **Images** (`src/quoridor/view/images`) : pions, fantômes, Pac-Man, pac-gomme, mur et point gris
  (réduites à 160 px pour un rendu net). Elles sont rangées dans `src` pour être copiées automatiquement
  par IntelliJ avec les classes. Si une image manque, un rond de couleur la remplace (et la console l'indique) : le jeu
  reste jouable. Pendant le bonus de Pac-Man, les fantômes sont dessinés "faibles" pour montrer qu'ils
  peuvent être mangés.
- **`PanneauPlateau`** dessine un plateau (cases, murs, cases jouables, aperçu du mur survolé, dernier
  coup) et convertit la souris en case ou en emplacement de mur. La taille des cases est recalculée à
  chaque dessin : le plateau s'adapte à la fenêtre. L'écran de jeu et l'écran de placement l'utilisent,
  ce qui supprime le code de dessin qui était en double au rendu 1.
- **`EcranDeJeu`** (patron de méthode) organise l'écran : le plateau et, à côté, le profil de chaque
  joueur (murs restants et posés, déplacements, vies en Pac-Man). Le profil du joueur dont c'est le tour
  est entouré. `EcranQuoridor` et `EcranPacman` ne définissent que le dessin des pions et le contenu
  des profils.
- **Tour de l'ordinateur visible (G3)** : un point gris marque la case que le dernier pion vient de
  quitter, le dernier mur posé est teinté en orange, et le profil entouré change à chaque tour.
- `EcranPlacementMurs` (G2) propose les trois niveaux de F1, `EcranFinDePartie` (G4) annonce le
  vainqueur, les scores et le niveau de Pac-Man, et propose de rejouer, changer les paramètres ou
  revenir au menu (C6 niveau 2).

### Le contrôleur

`QuoridorController` crée les parties et les écrans, et implémente `QuoridorObserver` pour enchaîner les
tours. Il ignore les clics pendant le tour de l'ordinateur et ne
lance un coup différé que si la partie concernée est toujours la partie en cours (sinon un coup prévu
juste avant un "retour au menu" se serait joué dans la partie suivante). Pour "Rejouer" en mode Pac-Man,
il mémorise les murs de la partie précédente.

### Gestion des erreurs et tests

- Les constructeurs vérifient leurs paramètres (`Parametres`, `Joueur`, `Plateau`, `Graphe.creerGrille`)
  et lèvent une `IllegalArgumentException` avec un message clair ; l'écran de paramètres l'affiche.
- `Main` installe un gestionnaire d'erreurs inattendues qui affiche une boîte de dialogue au lieu de
  laisser le jeu planter en silence.
- Le dossier `QUORIDOR/test` contient de petits tests sans bibliothèque externe (`LancerTests`) :
  graphe, murs, déplacements et sauts, règle "ne pas enfermer", victoire, 4 joueurs, chaque niveau d'IA,
  parties complètes contre l'ordinateur, et toutes les règles du mode Pac-Man (voir `INSTALL.md`).

## Utilisation de l'intelligence artificielle

Nous avons utilisé un assistant IA (Claude, d'Anthropic) pour nous aider sur ce projet, sans qu'il le
fasse à notre place. La base est notre travail : la conception du rendu 1 (plateau représenté par un
graphe, découpage MVC, premier diagramme de classes) et une première version du modèle, des écrans et
du contrôleur. Nous nous sommes servis de l'IA comme d'un appui pour :

- terminer les règles du mode Pac-Man et les différents niveaux de l'ordinateur ;
- retravailler l'interface (thème centralisé, plateau qui s'adapte à la fenêtre, intégration des
  images) ;
- écrire les petits tests, mettre à jour le diagramme UML et relire ce rapport.

Nous avons gardé la logique de départ (graphe, MVC, patrons Stratégie, Observateur et Patron de
méthode). Nous avons relu et testé ce que l'IA proposait, demandé des corrections quand le résultat ne
nous convenait pas (interface, images, commentaires, organisation des packages), et nous nous sommes
appuyés sur une explication détaillée du code pour en comprendre chaque partie.

## Limites et simplifications assumées

- **Bonus de Pac-Man** : le livret parle de "3 cases supplémentaires" ; nous autorisons de 1 à 3 cases,
  ce qui est plus simple à jouer à la souris. De même, un fantôme frénétique peut avancer de 1 ou 2 cases.
- **Pas de tirage au sort du premier joueur** en mode classique : le joueur 1 commence toujours (c'est
  donc l'humain qui commence contre l'ordinateur).
- **4 joueurs** : le nombre de murs suit l'écran de paramètres (8, 10 ou 12) comme demandé par C2, et non
  les 5 murs du livret.
- **Ordinateur difficile** : il regarde un seul coup à l'avance (il ne prévoit pas la réponse de
  l'adversaire). C'est suffisant pour battre un joueur qui ne pose pas de murs, mais un joueur attentif
  peut le battre.
