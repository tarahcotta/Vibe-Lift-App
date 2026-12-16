# Vital Strength on the web

A web companion to the Android app. It signs in with the same Firebase accounts
(project `old-bones`) and reads and writes the same Firestore documents, so a
workout logged here shows up on the phone and the other way round.

Works on desktop and phone browsers, and can be added to a phone's home screen
(it has a web app manifest and icons).

## What's in it

| Area | Web | Notes |
| --- | --- | --- |
| Sign in, create account, reset password | ✓ | Email and password only (Google sign-in isn't enabled on the project) |
| Profile questions | ✓ | Same six answers as the app; first run starts empty |
| Plan | ✓ | Rebuilt from the synced profile by `src/data/routineGenerator.ts`, a port of `RoutineGenerator.kt` |
| Log a workout | ✓ | Weight, reps, RPE, joint feel per set; prefilled from last time |
| History, progress, best lifts | ✓ | Weekly volume chart with a table view |
| AI suggestion | ✓ | Firebase AI Logic, same prompt as Android; needs App Check (reCAPTCHA Enterprise) |
| Delete account | ✓ | Removes profile, sessions and the sign-in |
| Progress photos, exercise videos, plate calculator, celebrations | – | Android only. Photos never leave the phone today |

**Keep the routine generator in step.** Android stores its routine only in Room, so
the web rebuilds it. If `RoutineGenerator.kt` changes, change the TypeScript port
too; `routineGenerator.test.ts` pins the current output. Android also reads
`recoveryGoals`, which isn't synced, so the web can't apply its longer-rest rule.

## Run it

```bash
cd web
npm ci
cp .env.example .env.local   # fill in the old-bones web app config
npm run dev
```

Against local emulators instead (no Firebase account needed; uses the real `firestore.rules`):

```bash
npm run emulators            # terminal 1, needs Java
printf 'VITE_FIREBASE_API_KEY=demo\nVITE_FIREBASE_PROJECT_ID=demo-vital\nVITE_FIREBASE_APP_ID=1:0:web:0\nVITE_USE_EMULATORS=1\n' > .env.emulator.local
npm run dev:emulator         # terminal 2
```

`npm test` runs the unit tests; `npm run build` type-checks and builds to `web/dist`.

## Deploy (Firebase Hosting)

`firebase.json` serves `web/dist` as a single-page app and builds it first.

```bash
npx -y firebase-tools@latest hosting:channel:deploy preview --project old-bones   # temporary preview URL
npx -y firebase-tools@latest deploy --only hosting --project old-bones            # live site
```

Before the first deploy, in the Firebase console for `old-bones`:

1. Register a web app and copy its config into `web/.env.local`.
2. App Check: register the web app with a reCAPTCHA Enterprise key and put the
   site key in `VITE_RECAPTCHA_ENTERPRISE_SITE_KEY`.
3. Authentication > Settings > Authorized domains: add any preview channel domain
   you want to sign in from (`old-bones.web.app` is already allowed).
