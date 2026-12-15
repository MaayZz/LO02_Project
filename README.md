# Projet LO02 : Schotten Totten

Ce projet est une adaptation en Java du jeu de cartes Schotten Totten realisee dans le cadre de l'UE LO02 a l'UTT.

Le jeu se joue a deux (joueurs humains ou joueurs virtuels) et reprend les regles de base, les variantes (comme la variante tactique), l'ajout de cartes d'extension ainsi que la sauvegarde et le chargement d'une partie. L'application fonctionne d'abord en ligne de commande puis avec une interface graphique basee sur le patron MVC.

Les consignes completes du projet sont disponibles ici : [Sujet du projet (PDF)](doc/PROJET_LO02_A26.pdf).

## Organisation en packages (`src/`)

- **`modele.cartes`** : `Couleur.java`, `Carte.java`, `Clan.java`, `CapaciteTactique.java`, `Tactique.java`, `FabriqueCarte.java`, `Main.java`, `Pioche.java`
- **`modele.plateau`** : `Borne.java`, `Plateau.java`, `Combinaison.java`, `VisiteurBorne.java`, `EvaluateurClassique.java`, `EvaluateurColinMaillard.java`
- **`modele.joueurs`** : `Joueur.java`, `Physique.java`, `Virtuel.java`, `Strategie.java`, `Aleatoire.java`, `Simple.java`
- **`modele.partie`** : `Parametre.java`, `Manche.java`, `Partie.java`, `GestionnaireSauvegarde.java`
- **`vue`** : `VueConsole.java`

## Repartition du travail (`src/`)

- **Etudiant 1 (Moteur, Plateau et Arbitrage)** : `Partie.java`, `Manche.java`, `Parametre.java`, `Plateau.java`, `Borne.java`, `Combinaison.java`, `VisiteurBorne.java`, `EvaluateurClassique.java`, `EvaluateurColinMaillard.java`, `GestionnaireSauvegarde.java`
- **Etudiant 2 (Cartes, Tactiques, Main, Pioche, Joueurs, IA et Vue console)** : `Couleur.java`, `Carte.java`, `Clan.java`, `CapaciteTactique.java`, `Tactique.java`, `FabriqueCarte.java`, `Main.java`, `Pioche.java`, `Joueur.java`, `Physique.java`, `Virtuel.java`, `Strategie.java`, `Aleatoire.java`, `Simple.java`, `VueConsole.java`

## Diagrammes UML

### Diagramme de classes

![Diagramme de classes](doc/diagramme_classes.png)

### Diagramme de sequence

![Diagramme de sequence](doc/diagramme_sequence.png)

## Compilation et execution

Pour compiler les fichiers Java dans le dossier `bin` :

```bash
javac -d bin $(find src -name "*.java")
```

Pour lancer le jeu en ligne de commande :

```bash
java -cp bin modele.partie.Partie
```
