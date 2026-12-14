# Grindly — RPG Habit & Focus Tracker (Android)

**Grindly** is a native Android RPG productivity app built with **Kotlin**, **Jetpack Compose (Material 3)**, **Room**, **Hilt**, **WorkManager**, and optional **Firebase Auth + Cloud Firestore** sync. Turn daily habits, one-time quests, and Pomodoro focus sessions into XP, Gold, and four RPG attributes (`STR`, `INT`, `DIS`, `FOC`).

## Key Features
- **Midnight Obsidian RPG Theme:** Low-glare dark slate palette (`#12151C`) with embedded `Plus Jakarta Sans` and tabular numerals (`tnum`).
- **Offline-First Architecture:** Works fully offline in **Guest Mode** with Room Database as the single source of truth; supports seamless migration to a Firebase account without losing local progress.
- **Core RPG Engine:** Level progression (`floor(100 * 1.2^(level - 1))`), HP penalties on missed daily habits via midnight WorkManager reset, Streak Shields, Gold Shop cosmetics, and `STR/INT/DIS/FOC` stat tracking.
- **Focus Arena:** Circular Canvas Pomodoro timer (`15 / 25 / 45 / 60 min`) with Focus Lock and wake-lock protection.
- **Hero Profile & Analytics:** Custom Canvas radar chart, 30-day GitHub-style activity heatmap, and 7/30-day reports.
- **Bilingual Support:** Full English (`EN`) and Turkish (`TR`) localization.

## Tech Stack
- **Language & UI:** Kotlin, Jetpack Compose (Material 3), Navigation Compose (type-safe `@Serializable` routes)
- **Local Storage:** Room Database (v2 with exported schemas), DataStore Preferences
- **DI & Background:** Dagger-Hilt, WorkManager
- **Cloud (Optional):** Firebase Authentication (Email/Password + Google Credential Manager) & Cloud Firestore

## Getting Started

### 1. Run Offline (No Backend Setup Required)
Grindly compiles and runs out-of-the-box without Firebase credentials. If `app/google-services.json` is not present, `app/build.gradle.kts` skips the Google Services plugin automatically and the app runs in **Offline Guest Mode**.

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

### 2. Optional: Connect Your Own Firebase Backend
Sensitive Firebase configuration and local environment files are excluded from version control (`.gitignore`). To enable Cloud Sync & Authentication:

1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/) and register an Android app with package name `com.yazilim.grindly`.
2. Enable **Authentication** (Email/Password and Google Sign-In) and **Cloud Firestore**.
3. Add your machine's debug SHA-1 / SHA-256 fingerprints (`./gradlew signingReport`) to your Firebase Android app settings for Google Sign-In.
4. Download `google-services.json` from Firebase Console and place it at `app/google-services.json` (see [app/google-services.json.example](app/google-services.json.example) for structure).
5. Deploy the security rules in [firestore.rules](firestore.rules) to your Firestore database.

## Security Notes
- `app/google-services.json`, `local.properties`, `.env*`, keystores (`*.jks`, `*.keystore`), and local database files are strictly ignored by `.gitignore`.
- [firestore.rules](firestore.rules) enforces `default deny`, strict owner isolation (`request.auth.uid == uid`), field whitelisting, and schema validation. Before launching paid subscriptions in production, replace `FakeBillingRepository` with Google Play Billing / RevenueCat and validate `isPro` server-side.
