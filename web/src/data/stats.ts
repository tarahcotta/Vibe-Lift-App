import type { Session } from "./types";

const DAY = 86_400_000;

/** Monday 00:00 local time of the week containing `t`. */
export function weekStart(t: number): number {
  const d = new Date(t);
  d.setHours(0, 0, 0, 0);
  const dow = (d.getDay() + 6) % 7; // Monday = 0
  d.setDate(d.getDate() - dow);
  return d.getTime();
}

export interface WeekBucket {
  start: number;
  sessions: number;
  volume: number;
}

/** The last `weeks` weeks, oldest first, including empty ones so gaps show. */
export function weeklyBuckets(sessions: Session[], weeks: number, now = Date.now()): WeekBucket[] {
  const thisWeek = weekStart(now);
  const out: WeekBucket[] = [];
  for (let i = weeks - 1; i >= 0; i--) {
    const d = new Date(thisWeek);
    d.setDate(d.getDate() - 7 * i);
    out.push({ start: d.getTime(), sessions: 0, volume: 0 });
  }
  for (const s of sessions) {
    const ws = weekStart(s.dateTimestamp);
    const b = out.find((x) => x.start === ws);
    if (b) {
      b.sessions += 1;
      b.volume += s.totalVolumeLbs;
    }
  }
  return out;
}

/** Consecutive weeks, ending this week or last, with at least one workout. */
export function weekStreak(sessions: Session[], now = Date.now()): number {
  const weeks = new Set(sessions.map((s) => weekStart(s.dateTimestamp)));
  let cursor = weekStart(now);
  if (!weeks.has(cursor)) cursor = weekStart(cursor - DAY);
  let n = 0;
  while (weeks.has(cursor)) {
    n += 1;
    cursor = weekStart(cursor - DAY);
  }
  return n;
}

export interface BestLift {
  exerciseName: string;
  weightLbs: number;
  reps: number;
  date: number;
}

/** Heaviest weight per exercise (ties go to more reps). Bodyweight-only sets are left out. */
export function bestLifts(sessions: Session[]): BestLift[] {
  const best = new Map<string, BestLift>();
  for (const s of sessions) {
    for (const set of s.sets) {
      if (set.weightLbs <= 0 || set.repsCompleted <= 0) continue;
      const cur = best.get(set.exerciseName);
      if (!cur || set.weightLbs > cur.weightLbs || (set.weightLbs === cur.weightLbs && set.repsCompleted > cur.reps)) {
        best.set(set.exerciseName, { exerciseName: set.exerciseName, weightLbs: set.weightLbs, reps: set.repsCompleted, date: s.dateTimestamp });
      }
    }
  }
  return [...best.values()].sort((a, b) => a.exerciseName.localeCompare(b.exerciseName));
}

/** Last time this exercise was logged, for "last time" hints in the logger. */
export function lastSetsFor(sessions: Session[], exerciseName: string) {
  for (const s of sessions) {
    const sets = s.sets.filter((x) => x.exerciseName === exerciseName);
    if (sets.length) return { date: s.dateTimestamp, sets };
  }
  return undefined;
}

export const fmtLbs = (n: number) => `${Math.round(n).toLocaleString()} lb`;
export const fmtDate = (t: number) => new Date(t).toLocaleDateString(undefined, { weekday: "short", month: "short", day: "numeric" });
export const fmtDuration = (sec: number) => {
  const m = Math.round(sec / 60);
  return m < 60 ? `${m} min` : `${Math.floor(m / 60)} h ${m % 60} min`;
};
