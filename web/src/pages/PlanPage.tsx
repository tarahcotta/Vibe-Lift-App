import { Link } from "react-router-dom";
import { useStore } from "../store";
import { ExerciseTable, shortDayName } from "../components/DayCard";

export function PlanPage() {
  const { routine, profile } = useStore();
  return (
    <>
      <header className="page-head row-between">
        <div>
          <h1 className="h1">Your plan</h1>
          <p className="muted">
            {routine.length}-day split for {profile?.availableEquipment.toLowerCase()}
            {profile && profile.jointHistory !== "None" && profile.jointHistory ? `, protecting ${profile.jointHistory.toLowerCase()}` : ""}.
          </p>
        </div>
        <Link className="btn ghost" to="/profile">Edit profile</Link>
      </header>
      <div className="stack-lg">
        {routine.map((day, i) => (
          <section className="card" key={day.dayName} aria-labelledby={`day-${i}`}>
            <div className="row-between">
              <div>
                <p className="eyebrow">Day {i + 1}</p>
                <h2 className="h3" id={`day-${i}`}>{shortDayName(day.dayName)}</h2>
              </div>
              <Link className="btn secondary" to={`/log/${i + 1}`} aria-label={`Start Day ${i + 1}: ${shortDayName(day.dayName)}`}>Start</Link>
            </div>
            <p className="muted">{day.focusSummary}</p>
            <ExerciseTable day={day} />
          </section>
        ))}
      </div>
    </>
  );
}
