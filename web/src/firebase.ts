import { initializeApp, type FirebaseApp } from "firebase/app";
import { initializeAppCheck, ReCaptchaEnterpriseProvider } from "firebase/app-check";
import { connectAuthEmulator, getAuth, type Auth } from "firebase/auth";
import { connectFirestoreEmulator, getFirestore, type Firestore } from "firebase/firestore";
import type { GenerativeModel } from "firebase/ai";

const env = import.meta.env;

const config = {
  apiKey: env.VITE_FIREBASE_API_KEY,
  authDomain: env.VITE_FIREBASE_AUTH_DOMAIN,
  projectId: env.VITE_FIREBASE_PROJECT_ID,
  storageBucket: env.VITE_FIREBASE_STORAGE_BUCKET,
  messagingSenderId: env.VITE_FIREBASE_MESSAGING_SENDER_ID,
  appId: env.VITE_FIREBASE_APP_ID,
};

/** False until the web app is registered in Firebase and its config is in .env.local. */
export const isFirebaseConfigured = Boolean(config.apiKey && config.appId && config.projectId);

let app: FirebaseApp | undefined;
let auth: Auth | undefined;
let db: Firestore | undefined;
let modelPromise: Promise<GenerativeModel> | undefined;

if (isFirebaseConfigured) {
  app = initializeApp(config);

  // App Check must start before any other Firebase call so AI Logic requests carry a token.
  const siteKey = env.VITE_RECAPTCHA_ENTERPRISE_SITE_KEY;
  if (siteKey) {
    if (env.DEV) {
      // Prints a debug token in the console; register it in Firebase > App Check > Manage debug tokens.
      (self as unknown as { FIREBASE_APPCHECK_DEBUG_TOKEN?: boolean }).FIREBASE_APPCHECK_DEBUG_TOKEN = true;
    }
    initializeAppCheck(app, {
      provider: new ReCaptchaEnterpriseProvider(siteKey),
      isTokenAutoRefreshEnabled: true,
    });
  }

  auth = getAuth(app);
  db = getFirestore(app);
  if (env.VITE_USE_EMULATORS === "1") {
    connectAuthEmulator(auth, "http://127.0.0.1:9099", { disableWarnings: true });
    connectFirestoreEmulator(db, "127.0.0.1", 8080);
  }
}

export function requireAuth(): Auth {
  if (!auth) throw new Error("Firebase is not configured");
  return auth;
}
export function requireDb(): Firestore {
  if (!db) throw new Error("Firebase is not configured");
  return db;
}
/**
 * Same model as the Android AIRecommendationsCard, through the Gemini Developer API backend.
 * Loaded on demand so the AI SDK isn't in the first download.
 */
export function aiModel(): Promise<GenerativeModel> | undefined {
  if (!app || env.VITE_USE_EMULATORS === "1") return undefined;
  const a = app;
  modelPromise ??= import("firebase/ai").then(({ getAI, getGenerativeModel, GoogleAIBackend }) =>
    getGenerativeModel(getAI(a, { backend: new GoogleAIBackend() }), { model: "gemini-3.5-flash" }),
  );
  return modelPromise;
}
