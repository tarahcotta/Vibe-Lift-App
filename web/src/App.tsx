import { Navigate, Route, Routes } from "react-router-dom";
import { useStore } from "./store";
import { Layout } from "./components/Layout";
import { SignInPage } from "./pages/SignInPage";
import { ProfilePage } from "./pages/ProfilePage";
import { TodayPage } from "./pages/TodayPage";
import { PlanPage } from "./pages/PlanPage";
import { LogPage } from "./pages/LogPage";
import { ProgressPage } from "./pages/ProgressPage";
import { HistoryPage } from "./pages/HistoryPage";
import { AccountPage } from "./pages/AccountPage";

export function App() {
  const { user, profile, status, error, refresh } = useStore();

  if (user === undefined || (user && status === "loading" && !profile)) {
    return (
      <main className="center-screen" aria-busy="true">
        <p className="muted">Loading your training…</p>
      </main>
    );
  }
  if (!user) return <SignInPage />;
  if (status === "error") {
    return (
      <main className="center-screen">
        <div className="card narrow" role="alert">
          <h1 className="h2">Couldn't load your data</h1>
          <p className="muted">{error}</p>
          <button className="btn primary" onClick={() => void refresh()}>Try again</button>
        </div>
      </main>
    );
  }
  if (!profile) return <ProfilePage firstRun />;

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<TodayPage />} />
        <Route path="plan" element={<PlanPage />} />
        <Route path="log/:day" element={<LogPage />} />
        <Route path="progress" element={<ProgressPage />} />
        <Route path="history" element={<HistoryPage />} />
        <Route path="account" element={<AccountPage />} />
        <Route path="profile" element={<ProfilePage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
