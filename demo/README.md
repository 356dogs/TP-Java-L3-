# AstroUPHF - Gestion de missions

## Prérequis

- JDK 17 ou version ultérieure
- Maven

## Lancer le programme

Depuis le dossier `demo` :

```bash
mvn compile exec:java -Dexec.mainClass=fr.uphf.TPJAVA.Main
```

Le programme génère des personnes, une planète et ses zones, puis lance une
simulation sans demander de saisie. Il affiche la planification, le résultat
et les rapports précédents. Le rapport de la nouvelle mission est sauvegardé
automatiquement dans la base H2.

## Lancer les tests

Depuis le dossier `demo` :

```bash
mvn test
```

Les tests JUnit 5 se trouvent dans `src/test/java`.
