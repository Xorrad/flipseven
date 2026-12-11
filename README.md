# Flip Seven

[![Tests](https://github.com/Xorrad/flipseven/actions/workflows/ci.yml/badge.svg)](https://github.com/Xorrad/flipseven/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/Xorrad/flipseven)](https://github.com/Xorrad/flipseven/releases/latest)

![Capture d'écran du jeu](screenshot.png)

## Sommaire

- [Introduction](#introduction)
- [Fonctionnalités](#fonctionnalités)
- [Difficultés](#difficultés)
- [Utilisation](#utilisation)

## Introduction
Projet d'IHM pour l'année 2026-2027 sur le jeu de cartes Flip 7, réalisé en Kotlin avec
Compose Desktop par :
- Aymeric Emond

L'organisation du code est décrite dans [ARCHITECTURE.md](ARCHITECTURE.md).

## Fonctionnalités

### Partie
Au lancement, on choisit le nombre de joueurs (2 à 6) et de manches (1 à 10).
Chaque joueur est représenté par une forme et une couleur (Cercle, Carré, Triangle...)
et ils sont placés autour de la pioche.  
À son tour, un joueur pioche une carte en cliquant sur la pioche, ou s'arrête avec le bouton
`Stay` pour garder ses points. Piocher deux fois le même nombre le fait perdre (busted) et il ne
marque aucun point pour la manche. La partie se termine sur un écran de résultats avec le score
de chaque manche et le total.

### Cartes
- **Nombres** (0 à 12) : autant d'exemplaires que leur valeur (un seul 0).
- **Bonus** (+2 à +10, ×2) : s'ajoutent au score, le ×2 double le score de la manche.
- **Actions** (3 exemplaires de chaque) :
  - *Freeze* : le joueur ciblé s'arrête pour la manche.
  - *Flip Three* : le joueur ciblé pioche 3 cartes d'un coup.
  - *Second Chance* : annule le prochain doublon du joueur.

Pour Freeze et Flip Three, le joueur qui pioche la carte choisit sa cible en cliquant sur un joueur.

### Interface / Animations
Les cartes sont dessinées entièrement en Compose (pas d'images). Les cartes se retournent en 3D
puis volent jusqu'à la main du joueur, une croix rouge apparaît sur la main d'un joueur éliminé,
la Second Chance se brise quand elle est utilisée et des confettis tombent sur l'écran de victoire.
Cliquer pendant une animation permet de la passer.

## Difficultés
- Garder la logique du jeu simple malgré les animations : l'état du jeu n'est modifié qu'une fois
  l'animation terminée.
- Les règles de Flip Three combinées à Second Chance, avec des tests unitaires pour chaque cas.
- Un rectangle noir apparaissait dans la fenêtre maximisée sous Linux (XWayland), corrigé en créant
  directement la fenêtre à la taille de l'écran.

## Utilisation
Le projet utilise le Kotlin Toolchain via les scripts `kotlin` (Linux/macOS) et `kotlin.bat` (Windows),
aucune installation n'est nécessaire.

```sh
./kotlin run -m desktopApp   # lancer le jeu
./kotlin test                # lancer les tests
```

Un `.jar` (Linux et Windows) et un `.exe` Windows sont générés à chaque push par
[GitHub Actions](.github/workflows/ci.yml), téléchargeables depuis l'onglet *Actions*.
