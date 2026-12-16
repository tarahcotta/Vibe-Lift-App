import { describe, expect, it } from "vitest";
import { adjustRest, generateRoutine, nextDayIndex } from "./routineGenerator";

const base = { age: 45, scheduleDaysPerWeek: 3, availableEquipment: "Dumbbells & Kettlebells", jointHistory: "None" };

describe("generateRoutine (parity with RoutineGenerator.kt)", () => {
  it("builds a 3-day split with the Kotlin day names", () => {
    const r = generateRoutine(base);
    expect(r.map((d) => d.dayName)).toEqual([
      "Day 1: Spine & Hip Strength + Push",
      "Day 2: Hips, Grip & Lower Back",
      "Day 3: Balance, Stability & Loaded Carries",
    ]);
    expect(r[0].exercises[0].exerciseName).toBe("Goblet Squat (Heavy)");
    expect(r[0].exercises[0].rpe).toBe("RPE 7-8");
  });

  it("clamps days to 2..4", () => {
    expect(generateRoutine({ ...base, scheduleDaysPerWeek: 5 })).toHaveLength(4);
    expect(generateRoutine({ ...base, scheduleDaysPerWeek: 1 })).toHaveLength(2);
  });

  it("swaps exercises for joint history and equipment", () => {
    const r = generateRoutine({ ...base, availableEquipment: "Full Barbell Gym", jointHistory: "Knees, Shoulders" });
    expect(r[0].exercises.map((e) => e.exerciseName)).toEqual([
      "Barbell Box Squat",
      "Bent-Over Barbell Row",
      "Neutral Grip Dumbbell Floor Press",
      "Reverse Lunge or Step-Up",
      "Farmer's Walk (Heavy Carry)",
    ]);
    const back = generateRoutine({ ...base, jointHistory: "Lower Back" });
    expect(back[1].exercises[0].exerciseName).toBe("Trap Bar / Dumbbell RDL");
  });

  it("lengthens rest and lowers effort over 55", () => {
    const r = generateRoutine({ ...base, age: 60 });
    expect(r[0].exercises[0].restPeriod).toBe("135s");
    expect(r[0].exercises[0].rpe).toBe("RPE 6-7");
  });

  it("adjustRest leaves non-second values alone", () => {
    expect(adjustRest("90s", 1.5)).toBe("135s");
    expect(adjustRest("1 min", 1.5)).toBe("1 min");
  });
});

describe("nextDayIndex", () => {
  const r = generateRoutine(base);
  it("starts at day 1 with no history", () => expect(nextDayIndex(r, undefined)).toBe(0));
  it("moves to the day after the last one logged, wrapping", () => {
    expect(nextDayIndex(r, r[0].dayName)).toBe(1);
    expect(nextDayIndex(r, r[2].dayName)).toBe(0);
  });
  it("falls back to day 1 for titles not in the plan", () => expect(nextDayIndex(r, "Custom")).toBe(0));
});
