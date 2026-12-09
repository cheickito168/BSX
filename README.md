# BSX

Base Android native propre : Kotlin, CMake et compilation APK dans GitHub Actions.

## Configuration

- Android Gradle Plugin : 8.5.2
- Gradle : 8.7
- Kotlin : 2.0.20
- JDK : 17
- Android SDK : 34
- NDK : 26.3.11579264
- CMake : 3.22.1
- ABI : arm64-v8a
- minSdk : 26

## Compilation

Chaque push sur `main`, pull request vers `main` ou lancement manuel déclenche **Android CI**.
Le workflow exécute les tests, compile l'APK debug et le publie comme artefact `bsx-debug-apk`.

## Périmètre de sécurité

Cette base ne contient aucune fonction d'injection, d'interception réseau, de modification
ou de surveillance d'autres applications. Les fichiers natifs et les classes de fonctions
sont des points de départ inertes ; toute fonctionnalité future devra rester dans BSX et
respecter le consentement explicite de l'utilisateur.
