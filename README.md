# BSX

Projet Android natif Kotlin avec compilation APK automatisée par GitHub Actions.

## Compilation

Chaque push sur `main`, chaque pull request vers `main` et chaque lancement manuel déclenchent le workflow **Android CI**.

L'APK de débogage est disponible dans les artefacts du workflow sous le nom `bsx-debug-apk`.

## Version actuelle

Cette base fournit une application Android locale minimale et une chaîne CI de compilation. Elle n'interagit pas avec la mémoire, les processus ou le trafic réseau d'autres applications et ne contourne pas leurs mécanismes de sécurité.
