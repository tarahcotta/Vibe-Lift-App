import { useEffect, useMemo, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { useStore } from "../store";
import { buildSession, type NewSet } from "../data/sessionStore";
import { lastSetsFor } from "../data/stats";
import { FEEL_OPTIONS, JOINT_FEEL_OPTIONS } from "../data/types";
import { shortDayName } from "../components/DayCard";

interface Row extends NewSet {
  key: string;
  done: boolean;
  weight: string;
  reps: string;
}

export function LogPage() {
  const { day: dayParam } = useParams();
  const { routine, sessions, addSession } = useStore();
  const navigate = useNavigate();
  const index = Number(dayParam) - 1;
  const day = routine[index];
  const [startedAt] = useState(() => Date.now());
  const [feel, setFeel] = useState<string>("");
  const [notes, setNotes] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const initialRows = useMemo<Row[]>(() => {
    if (!day) return [];
    return day.exercises.flatMap((ex) => {
      const last = lastSetsFor(sessions, ex.exerciseName);
      return Array.from({ length: ex.sets }, (_, i) => {
        const prev = last?.sets[i] ?? last?.sets[last.sets.length - 1];
        return {
          key: `${ex.orderIndex}-${i}`,
          exerciseName: ex.exerciseName,
          weightLbs: 0,
          repsCompleted: 0,
          rpeActual: 7,
          jointFeel: "Comfortable",
          done: false,
          weight: prev ? String(prev.weightLbs) : "",
          reps: prev ? String(prev.repsCompleted) : "",
        };
      });
    });
    // Rows are seeded once per visit; later session changes must not wipe what's typed.
  }, [day?.dayName]);
  const [rows, setRows] = useState<Row[]>(initialRows);
  useEffect(() => setRows(initialRows), [initialRows]);

  const doneCount = rows.filter((r) => r.done).length;
  const dirty = doneCount > 0 || notes.length > 0;

  useEffect(() => {
    if (!dirty) return;
    const warn = (e: BeforeUnloadEvent) => e.preventDefault();
    window.addEventListener("beforeunload", warn);
    return () => window.removeEventListener("beforeunload", warn);
  }, [dirty]);

  if (!day) {
    return (
      <div className="card narrow">
        <h1 className="h2">That workout isn't in your plan</h1>
        <Link to="/plan" className="btn primary">Back to your plan</Link>
      </div>
    );
  }

  const update = (key: string, patch: Partial<Row>) => setRows((rs) => rs.map((r) => (r.key === key ? { ...r, ...patch } : r)));

  async function save() {
    if (doneCount === 0) {
      setError("Tick at least one set as done before saving.");
      return;
    }
    if (!feel) {
      setError("Pick how the workout felt overall.");
      return;
    }
    setBusy(true);
    setError(null);
    const sets: NewSet[] = rows
      .filter((r) => r.done)
      .map((r) => ({
        exerciseName: r.exerciseName,
        weightLbs: Number(r.weight) || 0,
        repsCompleted: Math.trunc(Number(r.reps) || 0),
        rpeActual: r.rpeActual,
        jointFeel: r.jointFeel,
      }));
    try {
      await addSession(buildSession({ routineDayTitle: day.dayName, startedAt, finishedAt: Date.now(), overallFeel: feel, notes, sets }));
      navigate("/history", { state: { saved: true } });
    } catch (err) {
      setError(err instanceof Error ? `Couldn't save: ${err.message}` : "Couldn't save. Try again.");
      setBusy(false);
    }
  }

  return (
    <>
      <header className="page-head">
        <p className="eyebrow">Logging · Day {index + 1}</p>
        <h1 className="h1">{shortDayName(day.dayName)}</h1>
        <p className="muted">Weights and reps start from last time. Tick each set when it's done; unticked sets aren't saved.</p>
      </header>

      <div className="stack-lg">
        {day.exercises.map((ex) => {
          const exRows = rows.filter((r) => r.exerciseName === ex.exerciseName);
          return (
            <section className="card" key={ex.orderIndex} aria-labelledby={`ex-${ex.orderIndex}`}>
              <div className="row-between">
                <h2 className="h3" id={`ex-${ex.orderIndex}`}>{ex.exerciseName}</h2>
                <span className="tag">{ex.sets} × {ex.repRange} · {ex.rpe}</span>
              </div>
              <p className="muted small">{ex.coachingCues}</p>
              <div className="table-wrap">
                <table className="log-table">
                  <thead>
                    <tr>
                      <th scope="col">Set</th>
                      <th scope="col">Weight (lb)</th>
                      <th scope="col">Reps</th>
                      <th scope="col">Effort (RPE)</th>
                      <th scope="col">Joints</th>
                      <th scope="col">Done</th>
                    </tr>
                  </thead>
                  <tbody>
                    {exRows.map((r, i) => {
                      const label = `${ex.exerciseName}, set ${i + 1}`;
                      return (
                        <tr key={r.key} className={r.done ? "is-done" : undefined}>
                          <th scope="row" className="num set-no"><span className="mobile-only">Set </span>{i + 1}</th>
                          <td data-label="Weight (lb)"><input aria-label={`${label}, weight in pounds`} inputMode="decimal" value={r.weight} onChange={(e) => update(r.key, { weight: e.target.value.replace(/[^\d.]/g, "") })} /></td>
                          <td data-label="Reps"><input aria-label={`${label}, reps`} inputMode="numeric" value={r.reps} onChange={(e) => update(r.key, { reps: e.target.value.replace(/\D/g, "") })} /></td>
                          <td data-label="Effort (RPE)">
                            <select aria-label={`${label}, effort`} value={r.rpeActual} onChange={(e) => update(r.key, { rpeActual: Number(e.target.value) })}>
                              {[5, 6, 7, 8, 9, 10].map((n) => <option key={n} value={n}>{n}</option>)}
                            </select>
                          </td>
                          <td data-label="Joints">
                            <select aria-label={`${label}, joint feel`} value={r.jointFeel} onChange={(e) => update(r.key, { jointFeel: e.target.value })}>
                              {JOINT_FEEL_OPTIONS.map((o) => <option key={o}>{o}</option>)}
                            </select>
                          </td>
                          <td className="center done-cell" data-label="Done">
                            <label className="done-toggle-wrap"><span className="done-toggle"><input type="checkbox" className="check" aria-label={`${label} done`} checked={r.done} onChange={(e) => update(r.key, { done: e.target.checked })} /><span className="mobile-only">Done</span></span></label>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </section>
          );
        })}

        <section className="card" aria-labelledby="finish-h">
          <h2 className="h3" id="finish-h">Finish</h2>
          <fieldset className="choice-group">
            <legend>How did it feel overall?</legend>
            <div className="chips">
              {FEEL_OPTIONS.map((f) => (
                <label key={f} className="chip">
                  <input type="radio" name="feel" checked={feel === f} onChange={() => setFeel(f)} />
                  <span>{f}</span>
                </label>
              ))}
            </div>
          </fieldset>
          <label className="field">
            <span>Notes (optional)</span>
            <textarea rows={3} maxLength={5000} value={notes} onChange={(e) => setNotes(e.target.value)} />
          </label>
          <div aria-live="polite">{error && <p className="error">{error}</p>}</div>
          <div className="row">
            <button className="btn primary" onClick={() => void save()} disabled={busy}>
              {busy ? "Saving…" : `Save workout (${doneCount} ${doneCount === 1 ? "set" : "sets"})`}
            </button>
            <button
              className="btn ghost"
              onClick={() => {
                if (!dirty || window.confirm("Leave without saving? Ticked sets will be lost.")) navigate(-1);
              }}
            >
              Cancel
            </button>
          </div>
        </section>
      </div>
    </>
  );
}
