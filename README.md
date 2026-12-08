# BSX

Cloneur Android natif. Une application se clone dans l'espace privé, puis s'ouvre avec
un panneau de réglages superposé.

## Compilation

Chaque push sur `main`, chaque pull request et chaque lancement manuel déclenchent le
workflow **Android CI**, qui installe le NDK, compile l'injecteur et la bibliothèque,
puis publie l'APK dans `bsx-debug-apk`.

## Prérequis d'exécution

- Appareil rooté ou émulateur avec `adb root`.
- Autorisation de superposition accordée à BSX.

## Utilisation

1. `ROOT` puis `OVERLAY` sur l'écran d'accueil.
2. `CLONER` sur la fiche du jeu.
3. `ENTRER` : l'injection se fait pendant le démarrage, le panneau s'ouvre ensuite.

## Structure

| Chemin | Rôle |
| --- | --- |
| `app/src/main/cpp/inject.c` | attache ptrace, `dlopen` distant, détachement |
| `app/src/main/cpp/payload.c` | hooks il2cpp, extraction, boucle |
| `app/src/main/java/com/bsx/app/Cloner.kt` | copie de référence et empreinte |
| `app/src/main/java/com/bsx/app/Watcher.kt` | guetteur et injection automatique |
| `app/src/main/java/com/bsx/app/OverlayService.kt` | panneau flottant |

## Notes

Aucun fichier du jeu n'est modifié. Tout tient en mémoire vive et le traceur est
détaché immédiatement après le chargement de la bibliothèque.# BSX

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
