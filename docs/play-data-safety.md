# Play Console Data safety notes

Use with the [privacy policy draft](privacy-policy.md). Check each answer against the final build before submitting.

**Does the app collect or share user data?** Yes, collects. Not shared with third parties (Firebase/Google act as service providers).
**Encrypted in transit?** Yes (Firebase uses TLS).
**Can users request deletion?** Yes. A deletion path (in-app or web/email) must exist before submitting.

| Play data type | Collected | Optional | Purpose |
|---|---|---|---|
| Personal info: Name, Email address, User IDs | Yes, only on Google sign-in | Yes | Account management, app functionality |
| Health and fitness: Fitness info | Yes (workout logs, effort) | No (core feature) | App functionality |
| Health and fitness: Health info | Yes (joints to protect, joint comfort) | Yes | App functionality, personalization |
| Photos | No. Progress photos never leave the device | | |
| App activity: App interactions | Yes (Analytics) | No | Analytics |
| App info and performance: Crash logs, Diagnostics | Yes (Crashlytics, Performance) | No | App functionality, analytics |
| Device or other IDs | Yes (Firebase installation ID, App Check) | No | Analytics, fraud prevention |

Also in Play Console:
- **Health apps declaration:** the app is fitness tracking, not a medical device. Keep store copy free of diagnosis or bone-density claims.
- **Target audience:** 18+.
- **Account deletion URL:** required because the app offers account creation.
