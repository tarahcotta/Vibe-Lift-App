import { useStore } from "../store";
import { bestLifts, fmtDate, fmtLbs, weekStreak, weeklyBuckets } from "../data/stats";
import { WeeklyChart } from "../components/WeeklyChart";
import { Link } from "react-router-dom";

export function ProgressPage() {
  const { sessions } = useStore();
  const weeks = weeklyBuckets(sessions, 12);
  const total = sessions.reduce((t, s) => t + s.totalVolumeLbs, 0);
  const lifts = bestLifts(sessions);
  const last30 = sessions.filter((s) => s.dateTimestamp > Date.now() - 30 * 86_400_000).length;

  if (sessions.length === 0) {
    return (
      <>
        <header className="page-head"><h1 className="h1">Progress</h1></header>
        <div className="card empty">
          <h2 className="h3">Your progress shows up here</h2>
          <p className="muted">Log a workout and you'll see weekly volume, streaks and your best lifts.</p>
          <Link className="btn primary" to="/">Go to today's workout</Link>
        </div>
      </>
    );
  }

  return (
    <>
      <header className="page-head"><h1 className="h1">Progress</h1></header>
      <dl className="kpis">
        <div className="card kpi"><dt>Workouts logged</dt><dd>{sessions.length}</dd></div>
        <div className="card kpi"><dt>Last 30 days</dt><dd>{last30}</dd></div>
        <div className="card kpi"><dt>Week streak</dt><dd>{weekStreak(sessions)}</dd></div>
        <div className="card kpi"><dt>Total lifted</dt><dd>{fmtLbs(total)}</dd></div>
      </dl>
      <section className="card"><WeeklyChart weeks={weeks} /></section>
      <section className="card" aria-labelledby="best-h">
        <h2 className="h3" id="best-h">Best lifts</h2>
        {lifts.length === 0 ? (
          <p className="muted">No weighted sets yet.</p>
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead><tr><th scope="col">Exercise</th><th scope="col">Best set</th><th scope="col">Date</th></tr></thead>
              <tbody>
                {lifts.map((l) => (
                  <tr key={l.exerciseName}>
                    <th scope="row">{l.exerciseName}</th>
                    <td className="num">{l.weightLbs} lb × {l.reps}</td>
                    <td>{fmtDate(l.date)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}
