# BSX

BSX est une application Android native destinée à organiser localement des références visuelles de skins.

## Fonctionnalités actuelles

- Import d'images JPEG, PNG et WebP depuis le sélecteur Android.
- Copie des images dans le stockage privé de l'application.
- Catalogue local avec aperçu, sélection, favoris et suppression.
- Raccourci de lancement de Blood Strike s’il est installé, sans modifier son processus ni ses fichiers.
- Limite de 20 Mo par image.
- Noyau JNI/C++ utilisé pour afficher la version du composant natif.

La sélection dans BSX ne change pas l'inventaire, les fichiers ou l'apparence de Blood Strike. Les images restent visibles uniquement dans BSX. Le raccourci ouvre l'application installée normalement : cette version ne crée pas de conteneur Android virtualisé et ne rend pas les skins actifs dans le jeu.

## Configuration verrouillée

- Android Gradle Plugin : 8.5.2
- Gradle : 8.7
- Kotlin : 2.0.20
- JDK : 17
- Android SDK : 34
- Build Tools : 34.0.0
- NDK : 26.3.11579264
- CMake : 3.22.1
- ABI : arm64-v8a
- minSdk : 24

## CI et compilation

Chaque push sur main ou feature/local-skin-manager, chaque pull request vers main et chaque lancement manuel déclenche Android CI.

Le workflow exécute les tests unitaires, compile l'APK debug et publie l'artefact bsx-debug-apk.

Commande locale, avec Gradle 8.7 et le SDK/NDK configurés :

    gradle :app:testDebugUnitTest
    gradle :app:assembleDebug

## Données et permissions

Les images sont stockées dans filesDir/skin-library. L'import utilise le sélecteur de contenu Android ; aucune permission générale de lecture du stockage n'est demandée. Aucune communication avec Blood Strike n'est effectuée et aucune donnée du jeu n'est modifiée.