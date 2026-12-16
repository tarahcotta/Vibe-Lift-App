import { useState, type FormEvent } from "react";
import { createUserWithEmailAndPassword, sendPasswordResetEmail, signInWithEmailAndPassword } from "firebase/auth";
import { requireAuth } from "../firebase";

type Mode = "signin" | "create" | "reset";

const messages: Record<string, string> = {
  "auth/invalid-credential": "That email and password don't match an account.",
  "auth/invalid-email": "Enter a valid email address.",
  "auth/email-already-in-use": "There's already an account with that email. Sign in instead.",
  "auth/weak-password": "Use at least 6 characters for your password.",
  "auth/too-many-requests": "Too many tries. Wait a few minutes, then try again.",
  "auth/network-request-failed": "You seem to be offline. Check your connection and try again.",
  "auth/user-not-found": "There's no account with that email.",
};

export function SignInPage() {
  const [mode, setMode] = useState<Mode>("signin");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  async function submit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      const auth = requireAuth();
      if (mode === "signin") await signInWithEmailAndPassword(auth, email.trim(), password);
      else if (mode === "create") await createUserWithEmailAndPassword(auth, email.trim(), password);
      else {
        await sendPasswordResetEmail(auth, email.trim());
        setNotice(`If ${email.trim()} has an account, a reset link is on its way.`);
      }
    } catch (err) {
      const code = (err as { code?: string }).code ?? "";
      setError(messages[code] ?? "Something went wrong. Try again.");
    } finally {
      setBusy(false);
    }
  }

  const title = mode === "signin" ? "Sign in" : mode === "create" ? "Create your account" : "Reset your password";

  return (
    <main className="center-screen">
      <div className="card narrow">
        <div className="brand brand-lg">
          <img src="/favicon.svg" alt="" width={36} height={36} />
          <span>Vital Strength</span>
        </div>
        <h1 className="h2">{title}</h1>
        <p className="muted">
          {mode === "reset"
            ? "We'll email you a link to set a new password."
            : "Use the same account as the Android app. Your plan and workouts follow you."}
        </p>
        <form onSubmit={submit} className="stack" noValidate={false}>
          <label className="field">
            <span>Email</span>
            <input type="email" autoComplete="email" required value={email} onChange={(e) => setEmail(e.target.value)} />
          </label>
          {mode !== "reset" && (
            <label className="field">
              <span>Password</span>
              <input
                type="password"
                autoComplete={mode === "create" ? "new-password" : "current-password"}
                required
                minLength={6}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </label>
          )}
          <div aria-live="polite">
            {error && <p className="error">{error}</p>}
            {notice && <p className="success">{notice}</p>}
          </div>
          <button className="btn primary full" disabled={busy}>
            {busy ? "Please wait…" : mode === "signin" ? "Sign in" : mode === "create" ? "Create account" : "Send reset link"}
          </button>
        </form>
        <div className="auth-switch">
          {mode === "signin" ? (
            <>
              <button className="link" onClick={() => setMode("reset")}>Forgot password?</button>
              <span>New here? <button className="link" onClick={() => setMode("create")}>Create an account</button></span>
            </>
          ) : (
            <button className="link" onClick={() => setMode("signin")}>Back to sign in</button>
          )}
        </div>
      </div>
    </main>
  );
}
