import { describe, expect, it } from "vitest";
import { bestLifts, weekStart, weekStreak, weeklyBuckets } from "./stats";
import type { Session } from "./types";

const at = (y: number, m: number, d: number) => new Date(y, m - 1, d, 10).getTime();
const sess = (t: number, vol = 100, sets: Session["sets"] = []): Session => ({
  id: t, routineDayTitle: "x", dateTimestamp: t, totalVolumeLbs: vol, totalSetsCompleted: sets.length, overallFeel: "", notes: "", durationSeconds: 0, sets,
});

describe("stats", () => {
  const now = at(2026, 12, 16); // a Wednesday
  it("weeks start on Monday", () => {
    expect(new Date(weekStart(now)).getDay()).toBe(1);
  });
  it("buckets include empty weeks", () => {
    const b = weeklyBuckets([sess(at(2026, 12, 15)), sess(at(2026, 12, 1), 50)], 4, now);
    expect(b.map((x) => x.sessions)).toEqual([0, 1, 0, 1]);
    expect(b[1].volume).toBe(50);
  });
  it("streak counts back from this week or last", () => {
    expect(weekStreak([sess(at(2026, 12, 9)), sess(at(2026, 12, 2))], now)).toBe(2);
    expect(weekStreak([sess(at(2026, 11, 20))], now)).toBe(0);
  });
  it("best lift prefers weight, then reps", () => {
    const set = (w: number, r: number) => ({ id: 1, sessionId: 1, exerciseName: "Row", setNumber: 1, weightLbs: w, repsCompleted: r, rpeActual: 7, jointFeel: "" });
    const b = bestLifts([sess(1, 0, [set(30, 8), set(30, 10)]), sess(2, 0, [set(25, 12), set(0, 20)])]);
    expect(b).toEqual([{ exerciseName: "Row", weightLbs: 30, reps: 10, date: 1 }]);
  });
});
