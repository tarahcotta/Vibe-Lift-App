import { useState } from "react";
import { Link } from "react-router-dom";
import { deleteUser } from "firebase/auth";
import { useStore } from "../store";
import { deleteSession } from "../data/sessionStore";
import { deleteDoc, doc } from "firebase/firestore";
import { requireDb } from "../firebase";

export function AccountPage() {
  const { user, profile, sessions, signOut } = useStore();
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function deleteAccount() {
    if (!user) return;
    if (!window.confirm("Delete your account and all workouts? This can't be undone, on the web or on your phone.")) return;
    setBusy(true);
    setError(null);
    try {
      await Promise.all(sessions.map((s) => deleteSession(user.uid, s)));
      await deleteDoc(doc(requireDb(), "users", user.uid, "profile", "main"));
      await deleteUser(user);
    } catch (err) {
      const code = (err as { code?: string }).code;
      setError(
        code === "auth/requires-recent-login"
          ? "For safety, sign out and sign back in, then delete your account. Your workouts were already removed."
          : "Couldn't delete your account. Try again.",
      );
      setBusy(false);
    }
  }

  return (
    <>
      <header className="page-head"><h1 className="h1">Account</h1></header>
      <section className="card stack">
        <p>Signed in as <strong>{user?.email}</strong></p>
        <p className="muted small">
          Profile: {profile?.age}, {profile?.strengthLevel?.toLowerCase()}, {profile?.scheduleDaysPerWeek} days a week.
        </p>
        <div className="row">
          <Link className="btn secondary" to="/profile">Edit profile</Link>
          <button className="btn ghost" onClick={() => void signOut()}>Sign out</button>
        </div>
      </section>
      <section className="card stack" aria-labelledby="danger-h">
        <h2 className="h3" id="danger-h">Delete account</h2>
        <p className="muted">Removes your profile, every logged workout and your sign-in. Progress photos live only on your phone and aren't affected.</p>
        <div aria-live="polite">{error && <p className="error">{error}</p>}</div>
        <div><button className="btn danger" onClick={() => void deleteAccount()} disabled={busy}>{busy ? "Deleting…" : "Delete account"}</button></div>
      </section>
      <p className="fineprint">
        The web version covers your plan, logging and progress. Exercise videos, progress photos and the plate calculator are in the Android app.
      </p>
    </>
  );
}
