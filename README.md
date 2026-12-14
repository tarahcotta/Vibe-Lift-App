# Women's Strength (Vibe Lift)

A native Android strength-training app for women in midlife and beyond. It builds progressive-overload routines around bone health, joint history and available equipment, logs every set, and shows progress over time.

Built with Kotlin and Jetpack Compose. The project started as an export from Google AI Studio and is being prepared for release on Google Play.

> **Not medical advice.** The app is a training tool. It does not diagnose, treat or monitor any condition. The bone-density card is an educational illustration of published training research, not a measurement or prediction of anyone's bone health. Talk to a clinician before starting a new exercise program.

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
- AI recommendations card that asks Gemini for suggestions based on recent training.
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
- Research explainer: an interactive card that illustrates how bone-loading studies such as LIFTMOR describe changes over time with different training frequencies. It is educational content, not a personal estimate.

**Account**
- Optional Google sign-in with Firebase Authentication.
- Profile and workout history synced to Cloud Firestore; the app also works offline from a local Room database.

---

## Tech stack

| Area | Choice |
|---|---|
| Language / UI | Kotlin, Jetpack Compose, Material 3 |
| Architecture | Single activity, `ViewModel` + repository, Navigation Compose |
| Local data | Room (KSP) |
| Cloud | Firebase Auth, Cloud Firestore, Crashlytics, Analytics, Performance, App Check |
| AI | Gemini REST API via Retrofit |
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
- A Gemini API key from [Google AI Studio](https://aistudio.google.com/apikey) (for AI recommendations).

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

Never commit real keys. `.env`, `local.properties` and `debug.keystore` are git-ignored. `.env.example` holds placeholders only.

### Gemini

Read from `.env` by the Secrets Gradle Plugin and exposed as `BuildConfig.GEMINI_API_KEY`.

```properties
# .env
GEMINI_API_KEY=your-key-here
```

If the value is empty or still the placeholder, the AI card is disabled.

### Firebase

The app tries two sources, in order:

1. **`app/google-services.json`** (recommended). In the Firebase console, add an Android app with the package name from `applicationId` in `app/build.gradle.kts`, add your debug and release SHA-1 fingerprints, then download the file into `app/`. This file is not ignored by default; keep it out of public forks if you prefer.
2. **Environment variables at build time.** These are read with `System.getenv`, not from `.env`:
   ```bash
   export FIREBASE_API_KEY=...
   export FIREBASE_APP_ID=...
   export FIREBASE_PROJECT_ID=...
   export GOOGLE_WEB_CLIENT_ID=...   # OAuth web client ID, used for Google sign-in
   ```

In the Firebase console, also:
- Enable **Authentication → Google** as a sign-in provider.
- Create a **Cloud Firestore** database and deploy the rules in [`firestore.rules`](firestore.rules). They limit each user to their own `users/{uid}` documents.
- If you enforce **App Check**, register the Play Integrity provider for release builds.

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
├── network/              Gemini API service, network monitor
└── ui/
    ├── MainContainer.kt  Navigation shell and bottom bar
    ├── VitalViewModel.kt
    ├── screens/          Onboarding, Home, Dashboard, Active Logger, Calendar,
    │                     Progress, Photos, Library, Tools, Plate Calculator, Guide
    ├── components/       Cards, dialogs, charts, timers, video players, empty states
    └── theme/            Color, type, shape and plate tokens
firestore.rules           Firestore security rules
firebase-blueprint.json   Firestore data model
.scripts/                 One-off Python patch scripts from the AI Studio build process
```

---

## Testing

```bash
./gradlew :app:testDebugUnitTest
```

Includes Robolectric UI tests, an accessibility verification test, a Google sign-in configuration test and Roborazzi screenshot tests (reference images in `app/src/test/screenshots/`). Record new screenshots with `./gradlew :app:recordRoborazziDebug`.

---

## Before publishing

Items to resolve before a Google Play release:

- [ ] **Release signing.** `release` currently signs with `debug.keystore`. Play rejects debug-signed bundles. Create an upload key, store its passwords outside the repo, and enroll in Play App Signing.
- [ ] **Application ID.** `com.aistudio.vitalstrength.wlongevity.nxxjvm` was generated by AI Studio. It cannot change after the first upload, so pick the final ID first.
- [ ] **Gemini key in the client.** A key compiled into the app can be extracted. Restrict it in Google Cloud, or move calls behind Firebase AI Logic / a backend with App Check.
- [ ] **Privacy policy and Data safety form.** Required because the app collects account, health-adjacent fitness data and photos.
- [ ] **Health claims.** Keep store listing and in-app copy for the bone-density card educational, without diagnostic language.
- [ ] **Committed bundle.** `app_bundle_backup/app-release.aab` is checked in and copied into the build output by a Gradle hook. Remove it once real builds are signed.
- [ ] **Testing track.** New personal Play accounts need a closed test with 12+ testers for 14 days before production.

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
