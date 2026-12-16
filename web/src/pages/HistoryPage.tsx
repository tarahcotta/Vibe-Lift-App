import { useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { useStore } from "../store";
import { fmtDate, fmtDuration, fmtLbs } from "../data/stats";
import { shortDayName } from "../components/DayCard";
import type { Session } from "../data/types";

export function HistoryPage() {
  const { sessions, removeSession, refresh } = useStore();
  const location = useLocation();
  const justSaved = (location.state as { saved?: boolean } | null)?.saved;
  const [error, setError] = useState<string | null>(null);

  async function remove(s: Session, title: string) {
    if (!window.confirm(`Delete "${title}"? It's removed from your phone too, the next time it syncs.`)) return;
    try {
      await removeSession(s);
    } catch {
      setError("Couldn't delete that workout. Try again.");
    }
  }

  return (
    <>
      <header className="page-head row-between">
        <div>
          <h1 className="h1">History</h1>
          <p className="muted">Workouts from this site and your phone, newest first.</p>
        </div>
        <button className="btn ghost" onClick={() => void refresh()}>Refresh</button>
      </header>
      <div aria-live="polite">
        {justSaved && <p className="success banner">Workout saved. It's backed up and will appear on your phone.</p>}
        {error && <p className="error">{error}</p>}
      </div>
      {sessions.length === 0 ? (
        <div className="card empty">
          <h2 className="h3">No workouts yet</h2>
          <Link className="btn primary" to="/">Start today's workout</Link>
        </div>
      ) : (
        <ul className="stack history">
          {sessions.map((s) => (
            <li key={s.docId ?? s.id} className="card">
              <details>
                <summary>
                  <span className="history-title">{shortDayName(s.routineDayTitle)}</span>
                  <span className="muted small">
                    {fmtDate(s.dateTimestamp)} · {s.totalSetsCompleted} sets · {fmtLbs(s.totalVolumeLbs)}
                    {s.durationSeconds > 0 && ` · ${fmtDuration(s.durationSeconds)}`}
                  </span>
                </summary>
                {s.overallFeel && <p><strong>Felt:</strong> {s.overallFeel}</p>}
                {s.notes && <p className="notes">{s.notes}</p>}
                {s.sets.length > 0 && (
                  <div className="table-wrap">
                    <table className="data-table">
                      <thead><tr><th scope="col">Exercise</th><th scope="col">Set</th><th scope="col">Weight</th><th scope="col">Reps</th><th scope="col">RPE</th><th scope="col">Joints</th></tr></thead>
                      <tbody>
                        {s.sets.map((x, i) => (
                          <tr key={i}>
                            <th scope="row">{x.exerciseName}</th>
                            <td className="num">{x.setNumber}</td>
                            <td className="num">{x.weightLbs} lb</td>
                            <td className="num">{x.repsCompleted}</td>
                            <td className="num">{x.rpeActual}</td>
                            <td>{x.jointFeel}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
                <button className="btn danger-ghost" onClick={() => void remove(s, shortDayName(s.routineDayTitle))}>Delete workout</button>
              </details>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}
