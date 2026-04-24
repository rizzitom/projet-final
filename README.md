# World Of Evasion

Projet Java Swing de jeu d'aventure textuel.

## Lancer le jeu

1. Compiler les sources du dossier `src/jeu`.
2. Lancer la classe `jeu.Main`.

## Lancer les tests automatiques

Lancer la classe `jeu.JeuTest` avec les assertions actives.

## Sauvegardes

- Les parties sont enregistrees dans le dossier `sauvegardes/`.
- Les comptes utilisateurs sont enregistres dans `sauvegardes/joueurs.dat`.
- Une sauvegarde porte le nom `<pseudo>_<nom>.sav`.

## CheckStyle

Une configuration de depart est fournie dans
`config/checkstyle/google_checks.xml`.

Exemple de commande quand CheckStyle est disponible :

```powershell
java -jar checkstyle.jar -c config/checkstyle/google_checks.xml src/jeu/*.java
```
