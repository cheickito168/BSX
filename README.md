# BSX

Application Android native Kotlin avec un petit module JNI de diagnostic et une compilation APK automatisée.

## Compilation cloud

Chaque push sur `main`, pull request vers `main` ou lancement manuel déclenche **Android CI**.

Le workflow installe JDK 17, Gradle 8.7, Android SDK 34, NDK 26.3 et CMake 3.22.1. Il exécute les tests unitaires et compile l'APK de débogage.

L'APK est publié comme artefact GitHub Actions sous le nom `bsx-debug-apk`.

## Architecture

- `app/src/main/java/com/bsx/app` : interface Kotlin et préférences locales.
- `app/src/main/cpp` : bibliothèque JNI de diagnostic compilée par CMake.
- `app/src/test` : tests unitaires.

Le module natif est limité au diagnostic de l'application BSX. Le projet n'inspecte, ne modifie et n'injecte aucun code dans les autres applications et n'intercepte pas leur trafic réseau.
