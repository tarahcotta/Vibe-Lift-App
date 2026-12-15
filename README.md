# Vital Strength (Vibe Lift)

A native Android strength-training app for women in midlife and beyond. It builds progressive-overload routines around bone health, joint history and available equipment, logs every set, and shows progress over time.

Built with Kotlin and Jetpack Compose. The project started as an export from Google AI Studio and is being prepared for release on Google Play.

> **Not medical advice.** The app is a training tool. It does not diagnose, treat or monitor any condition, and it does not estimate bone density. Talk to a clinician before starting a new exercise program.

---

## Contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [Project structure](#project-structure)
- [Testing](#testing)
- [Before publishing](#before-publishing)
- [Design case study](#design-case-study)

---

## Features

**Plan**
- Onboarding and profile setup: age, strength level, equipment, training days, joint history, goals and target effort (RPE) range.
- Routine generator that builds a weekly program from the profile.
- AI suggestion card that asks Gemini (through Firebase AI Logic) for one tip based on recent training.
- Smart warm-up generator and pre-workout mobility card.

**Train**
- Active workout logger with swipe-to-complete sets, a rest timer and haptic feedback.
- RPE effort calibration and baseline calibration dialogs.
- Progressive-overload banner that suggests when to add load.
- Exercise substitution, form guides and exercise videos (YouTube and MuscleWiki).
- Plate calculator for barbell loading.

**Review**
- Dashboard, calendar and weekly summary.
- Weight-progression and load-bearing volume charts (Vico).
- Progress photos, stored on the device only.
- Research guide: educational summary of strength-training and bone-health research.

**Account**
- Optional sign-in with Firebase Authentication (email/password, or Google).
- Profile and workout history synced to Cloud Firestore; the app also works offline from a local Room database.

---

## Tech stack

| Area | Choice |
|---|---|
| Language / UI | Kotlin, Jetpack Compose, Material 3 |
| Architecture | Single activity, `ViewModel` + repository, Navigation Compose |
| Local data | Room (KSP) |
| Cloud | Firebase Auth, Cloud Firestore, Crashlytics, Analytics, Performance, App Check |
| AI | Gemini via Firebase AI Logic (no API key in the app), protected by App Check |
| Charts | Vico |
| Images | Coil |
| Tests | JUnit, Robolectric, Roborazzi screenshot tests |
| Build | Android Gradle Plugin 9.1, Kotlin 2.2, `minSdk 24`, `targetSdk 36` |

---

## Getting started

### Prerequisites

- A recent Android Studio release that supports AGP 9.1 (Gradle wrapper files are not committed; Android Studio will provision Gradle on first sync).
- JDK 17 or newer.
- A Firebase project (for sign-in and sync).
- Firebase AI Logic enabled in that project (Gemini Developer API) for the AI suggestion card.

The app still runs without Firebase or Gemini: sign-in and AI cards show a "not configured" state and everything else works locally.

### Steps

1. Clone the repo and open the root folder in Android Studio.
2. Create your local config (see [Configuration](#configuration)):
   ```bash
   cp .env.example .env
   ```
3. Add Firebase (`google-services.json` in `app/`, or environment variables).
4. Sync Gradle, then run the `app` configuration on an emulator or device.

Command line, once a Gradle wrapper exists:

```bash
./gradlew :app:assembleDebug        # debug APK
./gradlew :app:testDebugUnitTest    # unit + Robolectric tests
./gradlew :app:bundleRelease        # release bundle (see "Before publishing")
```

---

## Configuration

Never commit real keys. `.env`, `local.properties`, `google-services.json` and all keystores are git-ignored. `.env.example` holds placeholders only.

### Gemini (Firebase AI Logic)

No Gemini key is stored in the app. In the Firebase console, open **AI Logic**, choose the Gemini Developer API, and enforce **App Check** for it. The AI card shows "unavailable" if AI Logic isn't set up.

### Release signing

Create an upload key once (`keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000`), keep it outside the repo, and set these in the environment or `~/.gradle/gradle.properties`:

```properties
VITAL_UPLOAD_STORE_FILE=/absolute/path/to/upload.jks
VITAL_UPLOAD_STORE_PASSWORD=...
VITAL_UPLOAD_KEY_ALIAS=upload
VITAL_UPLOAD_KEY_PASSWORD=...
```

Without them `bundleRelease` produces an unsigned bundle. Enroll in Play App Signing on first upload.

### Firebase

The app tries two sources, in order:

1. **`app/google-services.json`** (recommended). In the Firebase console, add an Android app with the package name from `applicationId` in `app/build.gradle.kts`, add your debug and release SHA-1 fingerprints, then download the file into `app/`. It is git-ignored. The package name is now `com.vitalstrength.app`, so register a new Android app for it.
2. **Environment variables at build time.** These are read with `System.getenv`, not from `.env`:
   ```bash
   export FIREBASE_API_KEY=...
   export FIREBASE_APP_ID=...
   export FIREBASE_PROJECT_ID=...
   export GOOGLE_WEB_CLIENT_ID=...   # OAuth web client ID, used for Google sign-in
   ```

The Firebase project is **old-bones** (see `.firebaserc`). `firebase.json` turns on email/password sign-in and points at the Firestore rules, so with the [Firebase CLI](https://firebase.google.com/docs/cli) signed in you can fetch the config and deploy both:

```bash
npx -y firebase-tools@latest apps:list ANDROID --project old-bones
npx -y firebase-tools@latest apps:sdkconfig ANDROID <APP_ID> --project old-bones > app/google-services.json
npx -y firebase-tools@latest deploy --only auth,firestore:rules --project old-bones
```

The app uses the **(default)** Cloud Firestore database. The rules in [`firestore.rules`](firestore.rules) limit each user to their own `users/{uid}` documents and check the shape of every write.

For Google sign-in as well, enable **Authentication → Google** in the console and add your SHA-1 fingerprints to the Android app. If you enforce **App Check**, register the Play Integrity provider for release builds.

The data model is described in [`firebase-blueprint.json`](firebase-blueprint.json).

### MuscleWiki (optional)

Exercise videos fall back to a bundled dataset. A MuscleWiki API key can be set at runtime to enable live lookups.

---

## Project structure

```
app/src/main/java/com/example/
├── MainActivity.kt
├── data/                 Room entities + DAO, repository, Firebase auth & Firestore sync,
│   │                     routine generator, exercise library, local photo storage
│   └── musclewiki/       MuscleWiki API client and models
├── network/              Network monitor
└── ui/
    ├── MainContainer.kt  Navigation shell and bottom bar
    ├── VitalViewModel.kt
    ├── screens/          Onboarding, Home, Dashboard, Active Logger, Calendar,
    │                     Progress, Photos, Library, Tools, Plate Calculator, Guide
    ├── components/       Cards, dialogs, charts, timers, video players, empty states
    └── theme/            Color, type, shape and plate tokens
firestore.rules           Firestore security rules
firebase-blueprint.json   Firestore data model
docs/                     Privacy policy draft and Play Data safety notes
```

---

## Testing

```bash
./gradlew :app:testDebugUnitTest
```

Includes Robolectric UI tests, an accessibility verification test, a Google sign-in configuration test and Roborazzi screenshot tests (reference images in `app/src/test/screenshots/`). Record new screenshots with `./gradlew :app:recordRoborazziDebug`.

---

## Before publishing

Done in code:

- [x] Application ID `com.vitalstrength.app` and app name "Vital Strength".
- [x] Release signing from environment or Gradle properties; no debug key, no committed bundle.
- [x] Gemini moved to Firebase AI Logic with App Check; no key in the APK.
- [x] Unsupported health claims and generated sample data removed.

Still to do outside the code:

- [ ] Register `com.vitalstrength.app` in Firebase, add SHA-1s, download `google-services.json`.
- [ ] Enable Firebase AI Logic and enforce App Check.
- [ ] Publish the privacy policy ([draft](docs/privacy-policy.md)) at a public URL and complete Data safety ([notes](docs/play-data-safety.md)).
- [ ] Closed test with 12+ testers for 14 days before production.

---

## Design case study

*This section is a working outline for the portfolio write-up. Fill in the research and outcomes as they happen.*

### Problem

Most strength apps are built around younger lifters and aesthetic goals. Women in perimenopause and after face different priorities: preserving bone and muscle, training around joint history, and building confidence with heavier loads. Guidance on these topics tends to live in research papers rather than in tools people use mid-workout.

### Audience

- Women 40+ new to, or returning to, resistance training.
- Training at home or in a gym, with mixed equipment.
- Motivated by long-term health over appearance.

### Design principles

- **Low cognitive load mid-set.** Large targets, swipe-to-complete, a rest timer that starts itself and haptic confirmation, so logging doesn't pull attention from the lift.
- **Effort, not just weight.** RPE calibration teaches what "hard" should feel like, then the overload banner suggests load changes from that signal.
- **Safe progression.** Joint history shapes the routine; substitutions and form guides are one tap away.
- **Explain the why.** Research explainers connect training choices to published findings, framed as education rather than personal prediction.
- **Works offline, private by default.** Local storage first; progress photos never leave the device; sign-in is optional.
- **Accessible.** Content descriptions and semantic headings throughout, contrast tuned in theme tokens, and an automated accessibility test in the suite.

### Process

1. Rapid prototype in Google AI Studio.
2. Native Android build in Compose.
3. Heuristic review and Figma audit *(in progress)*.
4. Usability testing with closed-test participants *(planned)*.

### Research and outcomes

*To add: participant recruitment, tasks tested, key findings, design changes made in response, and metrics from the closed test.*

---

## License

No license has been chosen yet. All rights reserved until one is added.
