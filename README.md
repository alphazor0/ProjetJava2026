# Projet Java 2026 — Tournoi de volley

Application Java de simulation d’un tournoi de volley-ball à double élimination. Le tournoi accepte 4, 8 ou 16 équipes.

## Fonctionnalités

- Simulation des matchs et des sets selon les règles de volley-ball.
- Délai configurable entre les points.
- Exécution simultanée des matchs d’une même phase avec des threads Java.
- Tournoi à tableau principal et tableau secondaire, avec grande finale et finale décisive si nécessaire.
- Interface graphique Swing avec journal, scores, tableaux de progression, classement et affichage du vainqueur.
- Tests JUnit couvrant les règles des sets, les matchs, les threads et les formats de tournoi.

Les points sont attribués aléatoirement : la simulation ne modélise pas les capacités individuelles des joueurs.

## Prérequis

- JDK 21
- Maven (Eclipse peut gérer la construction Maven du projet)

## Ouvrir et lancer dans Eclipse

1. Importer le dossier comme **Existing Maven Project**.
2. Attendre la résolution des dépendances Maven.
3. Dans `src/main/java`, lancer `fr.seatech.volley.CApplication` avec **Run As → Java Application**.

## Tests et Javadoc

Les tests sont dans `src/test/java/fr/seatech/volley`. Ils peuvent être lancés depuis Eclipse en tant que tests JUnit.

Pour générer la documentation HTML, utiliser **Project → Generate Javadoc** depuis Eclipse et choisir le dossier `doc` comme destination.

## Principales classes

- `CEquipe` et `CSet` : modèle des équipes et application des règles d’un set.
- `CMatch` : simulation d’un match et publication des mises à jour de score.
- `CGestionnaireSimulation` : lancement des matchs d’une phase en parallèle et attente de leur fin.
- `CTournoi` : progression des tableaux, finale et classement final.
- `CFenetrePrincipale` et `CArbreTournoi` : interface Swing et représentation graphique des tableaux.

## Dépôt

[github.com/alphazor0/ProjetJava2026](https://github.com/alphazor0/ProjetJava2026)
