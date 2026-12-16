import { Link } from "react-router-dom";
import { useStore } from "../store";
import { nextDayIndex } from "../data/routineGenerator";
import { fmtDate, fmtLbs, weekStart, weekStreak } from "../data/stats";
import { AIInsight } from "../components/AIInsight";
import { ExerciseTable, shortDayName } from "../components/DayCard";

export function TodayPage() {
  const { routine, sessions, profile } = useStore();
  const idx = nextDayIndex(routine, sessions[0]?.routineDayTitle);
  const day = routine[idx];
  const thisWeek = sessions.filter((s) => s.dateTimestamp >= weekStart(Date.now()));
  const target = Math.min(4, profile?.scheduleDaysPerWeek ?? 3);
  const streak = weekStreak(sessions);

  return (
    <>
      <header className="page-head">
        <p className="eyebrow">{new Date().toLocaleDateString(undefined, { weekday: "long", month: "long", day: "numeric" })}</p>
        <h1 className="h1">Today</h1>
      </header>

      <div className="grid-2">
        <section className="card" aria-labelledby="next-h">
          <p className="eyebrow">Up next · Day {idx + 1} of {routine.length}</p>
          <h2 id="next-h" className="h2">{day ? shortDayName(day.dayName) : "No plan yet"}</h2>
          {day && <p className="muted">{day.focusSummary}</p>}
          <div className="row">
            <Link className="btn primary" to={`/log/${idx + 1}`}>Start workout</Link>
            <Link className="btn ghost" to="/plan">See full plan</Link>
          </div>
          {day && <ExerciseTable day={day} />}
        </section>

        <div className="stack">
          <section className="card" aria-labelledby="week-h">
            <h2 id="week-h" className="h4">This week</h2>
            <p className="stat">
              <span className="stat-num">{thisWeek.length}</span>
              <span className="stat-of">of {target} workouts</span>
            </p>
            <div className="meter" role="meter" aria-valuemin={0} aria-valuemax={target} aria-valuenow={thisWeek.length} aria-label="Workouts this week">
              <span style={{ width: `${Math.min(100, (thisWeek.length / target) * 100)}%` }} />
            </div>
            <p className="muted small">
              {streak === 0 ? "Train once this week to start a streak." : streak === 1 ? "Streak started. Train next week to keep it going." : `${streak} weeks in a row with at least one workout.`}
            </p>
          </section>

          <AIInsight sessions={sessions} />

          <section className="card" aria-labelledby="last-h">
            <h2 id="last-h" className="h4">Last workout</h2>
            {sessions[0] ? (
              <>
                <p><strong>{shortDayName(sessions[0].routineDayTitle)}</strong></p>
                <p className="muted small">
                  {fmtDate(sessions[0].dateTimestamp)} · {sessions[0].totalSetsCompleted} sets · {fmtLbs(sessions[0].totalVolumeLbs)} lifted
                </p>
                <Link to="/history" className="link">All workouts</Link>
              </>
            ) : (
              <p className="muted">Nothing logged yet. Workouts you log here or on your phone show up in both places.</p>
            )}
          </section>
        </div>
      </div>
    </>
  );
}
