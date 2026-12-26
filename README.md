# Suivi Marchés Démo (AI Studio)

Application Android native Kotlin + Jetpack Compose, données 100 % fictives
(6 marchés 2099), aucune permission INTERNET, aucun appel réseau.
Dashboard KPI, liste/recherche/filtres, fiche éditable, checklist dossier
8 pièces, rapport PDF/partage/impression, Room + DataStore, reset démo.

## Build APK via GitHub Actions (recommandé)

1. **Ayoub crée un repo privé** sur GitHub, ex. `auniversbat-blip/Suivi-Marches-Demo`
   (Muse ne peut pas créer de repo).
2. Pousser ce projet dans le repo (y compris `.github/workflows/build-apk.yml`
   et `debug.keystore`).
3. Onglet **Actions** → workflow **Build APK** (se lance au push, ou Run workflow).
4. Télécharger l'artifact **suivi-marches-demo-apk**, installer l'APK debug.

Configuration build : Java 21, compileSdk/targetSdk **35** (repli depuis 37),
Gradle wrapper 9.3.1, AGP 9.1.1.

## Signature debug

`debug.keystore` fixe (alias `androiddebugkey`, mots de passe `android`) inclus
pour installer les mises à jour par-dessus sans désinstaller. **Debug
uniquement** — jamais pour Play Store ; une release exige une clé d'upload
privée hors repo.

Régénérer : `keytool -genkeypair -keystore debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"`

## Build local (optionnel)

Android Studio ou JDK 21 + Android SDK 35, puis `./gradlew assembleDebug`.
Aucune clé API requise (`.env.example` placeholder commenté).
