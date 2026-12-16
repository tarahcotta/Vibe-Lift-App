import { describe, expect, it, vi } from "vitest";
vi.mock("../firebase", () => ({ requireDb: () => { throw new Error("no db in tests"); } }));
import { buildSession, docIdOf, parseSession } from "./sessionStore";

describe("buildSession", () => {
  const s = buildSession({
    routineDayTitle: "Day 1: Test",
    startedAt: 1_700_000_000_123,
    finishedAt: 1_700_000_000_123 + 61_500,
    overallFeel: "Strong & Energized",
    notes: "",
    sets: [
      { exerciseName: "Squat", weightLbs: 50, repsCompleted: 8, rpeActual: 7, jointFeel: "Comfortable" },
      { exerciseName: "Squat", weightLbs: 55, repsCompleted: 7.6, rpeActual: 12, jointFeel: "Comfortable" },
      { exerciseName: "Row", weightLbs: 30, repsCompleted: 10, rpeActual: 8, jointFeel: "Mild Tension" },
    ],
  });

  it("has exactly the fields firestore.rules allows", () => {
    expect(Object.keys(s).sort()).toEqual(
      ["id", "routineDayTitle", "dateTimestamp", "totalVolumeLbs", "totalSetsCompleted", "overallFeel", "notes", "durationSeconds", "sets"].sort(),
    );
    expect(Object.keys(s.sets[0]).sort()).toEqual(
      ["id", "sessionId", "exerciseName", "setNumber", "weightLbs", "repsCompleted", "rpeActual", "jointFeel"].sort(),
    );
  });

  it("uses whole numbers where the rules require ints, and clamps RPE", () => {
    for (const v of [s.id, s.dateTimestamp, s.durationSeconds, s.totalSetsCompleted]) expect(Number.isInteger(v)).toBe(true);
    expect(s.durationSeconds).toBe(61);
    expect(s.sets[1].repsCompleted).toBe(7);
    expect(s.sets[1].rpeActual).toBe(10);
  });

  it("numbers sets per exercise and totals volume", () => {
    expect(s.sets.map((x) => x.setNumber)).toEqual([1, 2, 1]);
    expect(s.totalVolumeLbs).toBe(50 * 8 + 55 * 7 + 30 * 10);
  });
});

describe("parseSession / docIdOf", () => {
  it("reads an Android document and keeps its doc id rule", () => {
    const parsed = parseSession({ id: 0, routineDayTitle: "Day 2", dateTimestamp: 1000, totalVolumeLbs: 10, sets: [{ exerciseName: "Row", weightLbs: 10, repsCompleted: 1 }] });
    expect(parsed.sets[0].setNumber).toBe(1);
    expect(docIdOf(parsed)).toBe("1000");
    expect(docIdOf({ ...parsed, id: 7 })).toBe("7");
    expect(docIdOf({ ...parsed, docId: "abc" })).toBe("abc");
  });
});
