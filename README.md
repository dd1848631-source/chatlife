# ChatVibe — Native Android Project

**Your Chat, Your Vibe.**

A modern Jetpack Compose & Material Design 3 messaging application supporting English and Hindi, 24 customizable themes, 10 bundled Google Fonts, groups, voice notes, photo/video sharing, and privacy controls.

## Current Mode

ChatVibe currently runs in **Local Device Mode** (Room SQLite + Jetpack DataStore) because Firebase setup was skipped during generation. All accounts, messages, groups, reactions, blocks, and reports are stored locally on-device with salted PBKDF2 password hashing and zero fake data.

## Key Features

- **12 Screens**: Splash, Welcome, Login (with Forgot Password), Registration (with live unique username check & Photo Picker avatar), Home, Chat List, Individual Chat, Theme Store, Font Store, Profile, Settings, and Privacy & Security.
- **Messaging & Groups**: Real-time reactive on-device conversations, Saved Notes, multi-account local switching, group creation & member management, photo/video sharing (Android Photo Picker), voice note recording/playback, emoji reactions, stickers, reply, edit/delete own messages, typing indicators, message search, and delivery/read ticks.
- **Theme & Font Store**: 24 handcrafted themes across 8 categories (Dark, Light, Neon, Pink, Purple, Blue, Green, Luxury), custom background/gradient/bubble colors, 5 message bubble shapes, 6 wallpapers (including 3 generated art assets), 10 bundled Google Fonts (`res/font/`), font size scaling, and live interactive previews.
- **Bilingual UI**: Switch seamlessly between **English** and **हिन्दी (Hindi)**.
- **Safety & Privacy**: Online/last seen toggles, read receipt & typing visibility toggles, block/unblock users (restricts messaging), safety reporting log, and a 4-digit App Lock PIN (hashed).

## Project Structure

- `app/src/main/java/com/example/`
  - `MainActivity.kt` — Edge-to-edge app entry, Navigation Compose routes, App Lock gate
  - `data/model/ChatModels.kt` — Room entities, enums, and UI models
  - `data/security/PasswordHasher.kt` — Salted PBKDF2 password & SHA-256 PIN hashing
  - `data/local/ChatVibeDao.kt` & `ChatVibeDatabase.kt` — Room SQLite layer
  - `data/local/PreferencesRepository.kt` — Jetpack DataStore preferences
  - `data/repository/ChatRepository.kt` — Auth, messaging, groups, media, safety logic
  - `viewmodel/ChatVibeViewModel.kt` — Reactive `StateFlow` orchestration
  - `ui/theme/` — `ChatVibeThemes.kt` (24 themes), `ChatVibeFonts.kt` (10 fonts), `Theme.kt`
  - `ui/i18n/AppStrings.kt` — Complete English & Hindi localization strings
  - `ui/components/CommonComponents.kt` — Chat bubbles, avatars, wallpapers, voice recorder/player
  - `ui/screens/` — All 12 app screens
- `app/src/main/res/` — Bundled `.ttf` fonts, generated wallpapers, adaptive launcher icon (`mipmap-*` & `drawable/`), strings, and XML configs
- `gradle/libs.versions.toml` — Version catalog for dependencies and plugins
- `build.gradle.kts`, `settings.gradle.kts`, `app/build.gradle.kts`, `gradlew`, `gradle/wrapper/`

## Build a Debug APK in Android Studio

1. **Extract** this ZIP archive to a local folder.
2. **Open** the extracted folder in **Android Studio** (Koala / Ladybug / Meerkat or newer with JDK 17+ / Android Gradle Plugin support).
3. **Sync Gradle**: Wait for Android Studio to download dependencies and sync `gradle/libs.versions.toml`.
4. **Signing Note (Important when building outside AI Studio)**:
   - `app/build.gradle.kts` currently configures `debugConfig` to look for `${rootDir}/debug.keystore` (which AI Studio generates automatically and is excluded from this archive for security hygiene).
   - Before building locally, either:
     - Copy your Android Studio debug keystore (`~/.android/debug.keystore` on macOS/Linux or `%USERPROFILE%\.android\debug.keystore` on Windows) into the project root as `debug.keystore`, **or**
     - In `app/build.gradle.kts`, remove `signingConfig = signingConfigs.getByName("debugConfig")` from `buildTypes.debug` so Android Studio uses its default debug keystore automatically.
5. **Build Debug APK**:
   - In Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**, **or**
   - From terminal:
     ```bash
     ./gradlew :app:assembleDebug
     ```
   - The generated APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Optional: Connecting Firebase Cloud Sync Later

To migrate from Local Device Mode to multi-device cloud sync:
1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Cloud Firestore**, **Firebase Authentication**, and **Firebase Storage**.
3. Register the Android package name `com.aistudio.chatvibe.qrmkzv`.
4. Download `google-services.json` into `app/`.
5. Uncomment the Firebase dependencies in `app/build.gradle.kts`, sync Gradle, and connect `ChatRepository` to Firestore / Auth / Storage.

## Permissions Used

- `RECORD_AUDIO` — Requested at runtime only when tapping the mic to record a voice note.
- `VIBRATE` — Optional haptic feedback preference.
- Zero broad storage permissions: photo and video selection uses the zero-permission Android Photo Picker (`PickVisualMedia`).
