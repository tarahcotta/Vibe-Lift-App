import type { RoutineDay } from "../data/types";

export function ExerciseTable({ day }: { day: RoutineDay }) {
  return (
    <div className="table-wrap">
      <table className="ex-table">
        <caption className="sr-only">Exercises for {day.dayName}</caption>
        <thead>
          <tr>
            <th scope="col">Exercise</th>
            <th scope="col">Sets × reps</th>
            <th scope="col">Rest</th>
            <th scope="col">Effort</th>
          </tr>
        </thead>
        <tbody>
          {day.exercises.map((ex) => (
            <tr key={ex.orderIndex}>
              <th scope="row">
                <span className="ex-name">{ex.exerciseName}</span>
                <span className="ex-goal">{ex.primaryGoal}</span>
                <span className="ex-cue">{ex.coachingCues}</span>
              </th>
              <td className="num" data-label="Sets × reps">{ex.sets} × {ex.repRange}</td>
              <td className="num" data-label="Rest">{ex.restPeriod}</td>
              <td className="num" data-label="Effort">{ex.rpe}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export const shortDayName = (dayName: string) => dayName.replace(/^Day \d+:\s*/, "");
