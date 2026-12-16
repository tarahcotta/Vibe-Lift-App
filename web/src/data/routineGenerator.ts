// Port of app/src/main/java/com/example/data/RoutineGenerator.kt.
// The Android app keeps its routine in Room only (it is not synced), so the web
// rebuilds the same routine from the synced profile. Keep this file in step with
// the Kotlin generator: same inputs must give the same days and exercises.
//
// One known gap: Android also reads `recoveryGoals` (rest x1.5 when it contains "CNS"),
// but that field is not synced to Firestore, so the web treats it as empty.
import type { Profile, RoutineDay, RoutineExercise } from "./types";

type Ex = [name: string, goal: string, sets: number, reps: string, rest: string, rpe: string, cues: string];

const has = (s: string, part: string) => s.toLowerCase().includes(part.toLowerCase());

export function adjustRest(original: string, multiplier: number): string {
  if (!original.endsWith("s")) return original;
  const n = Number(original.slice(0, -1));
  if (!Number.isInteger(n)) return original;
  return `${Math.trunc(n * multiplier)}s`;
}

interface Ctx {
  equipment: string;
  knee: boolean;
  back: boolean;
  shoulder: boolean;
  restMult: number;
  intensity: string;
}

function day(dayName: string, focusSummary: string, list: Ex[], restMult: number): RoutineDay {
  const exercises: RoutineExercise[] = list.map(([exerciseName, primaryGoal, sets, repRange, rest, rpe, coachingCues], i) => ({
    exerciseName,
    primaryGoal,
    sets,
    repRange,
    restPeriod: adjustRest(rest, restMult),
    rpe,
    coachingCues,
    orderIndex: i + 1,
  }));
  return { title: "Longevity Strength Split", dayName, focusSummary, exercises };
}

function fullBodyA(c: Ctx): RoutineDay {
  const barbell = has(c.equipment, "Barbell");
  const squat: Ex = barbell
    ? c.knee || c.back
      ? ["Barbell Box Squat", "Bone Density", 3, "6-8 reps", "120s", c.intensity, "Sit back onto box under control. Drive feet hard into floor on ascent."]
      : ["Barbell Back Squat", "Bone Density", 3, "6-8 reps", "120s", c.intensity, "Full axial loading for hip/spine density. Keep chest tall and brace core."]
    : has(c.equipment, "Dumbbell")
      ? ["Goblet Squat (Heavy)", "Bone Density", 3, "6-8 reps", "90s", c.intensity, "Hold heavy bell close to chest. Drive knees out over toes, tall spine."]
      : ["Tempo Bodyweight Squat + Hold", "Bone Density", 3, "10-12 reps", "60s", c.intensity, "3-second descent, 2-second pause at bottom to maximize tendon/bone strain."];
  const row: Ex = c.back
    ? ["Chest-Supported Dumbbell Row", "Posture & Scapular Strength", 3, "8-10 reps", "90s", c.intensity, "Eliminate lower back strain. Drive elbows back, squeeze shoulder blades."]
    : barbell
      ? ["Bent-Over Barbell Row", "Posture & Spine Support", 3, "8-10 reps", "90s", c.intensity, "Brace core tight, hinge at hips 45 degrees, pull bar to navel."]
      : ["Single-Arm Dumbbell Row", "Posture & Upper Back", 3, "8-10 reps", "90s", c.intensity, "Hand supported on bench. Pull dumbbell to hip, keep chest square."];
  const push: Ex = c.shoulder
    ? ["Neutral Grip Dumbbell Floor Press", "Joint Safety & Strength", 3, "8-10 reps", "90s", c.intensity, "Floor limits shoulder extension range, neutral grip protects rotator cuff."]
    : barbell
      ? ["Barbell Bench Press", "Upper Body Density", 3, "6-8 reps", "90s", c.intensity, "Plant feet firm, pull shoulder blades together, press bar with authority."]
      : ["Incline Dumbbell Press", "Upper Body & Shoulder Health", 3, "8-10 reps", "90s", c.intensity, "45-degree bench angle, press bells together smoothly."];
  return day(
    "Day 1: Spine & Hip Strength + Posture",
    "Strengthens bone density in your spine and hips, supports upright posture, and stabilizes your core.",
    [
      squat,
      row,
      push,
      ["Reverse Lunge or Step-Up", "Single-Leg Balance & Hip Stability", 3, "10-12 reps/leg", "60s", "RPE 7", "Press through front heel. Stabilize pelvis to protect knees and hips."],
      ["Farmer's Walk (Heavy Carry)", "Grip Strength & Core Stability", 3, "45s carry", "60s", "RPE 8", "Stand tall, stack ribs over pelvis, grip heavy bells firmly without leaning."],
    ],
    c.restMult,
  );
}

function fullBodyB(c: Ctx): RoutineDay {
  const hinge: Ex = c.back
    ? ["Trap Bar / Dumbbell RDL", "Bone Density (Hip/Spine)", 3, "8-10 reps", "120s", c.intensity, "Push hips back like closing a door with glutes. Keep weights tight to shins."]
    : has(c.equipment, "Barbell")
      ? ["Barbell Conventional Deadlift", "Bone Density & Posterior Chain", 3, "5-8 reps", "120s", c.intensity, "Prime movement for spinal and pelvic bone density. Lock lats, drive heels."]
      : ["Romanian Deadlift (RDL)", "Bone Density (Femur/Hip)", 3, "8-10 reps", "90s", c.intensity, "Soft knee bend, push hips back, stretch hamstrings, squeeze glutes to stand."];
  const press: Ex = c.shoulder
    ? ["Single-Arm Landmine or High Incline Press", "Shoulder Preservation", 3, "8-10 reps", "90s", "RPE 7", "Angled pressing trajectory protects shoulder impingement zone."]
    : ["Standing Overhead Dumbbell Press", "Spine Loading & Posture", 3, "8-10 reps", "90s", c.intensity, "Brace glutes and abs. Press bells overhead without arching lower back."];
  return day(
    "Day 2: Hips, Hamstrings & Mobility",
    "Builds hip and lower back bone strength, grip endurance, and core balance.",
    [
      hinge,
      press,
      ["Lat Pulldown or Band Assisted Pull-Up", "Posture & Scapular Health", 3, "10-12 reps", "90s", c.intensity, "Pull bar toward upper chest, initiate movement by pulling shoulder blades down."],
      ["Barbell / Dumbbell Hip Thrust", "Glute Capacity & Sacral Load", 3, "10-12 reps", "60s", "RPE 8", "Upper back rested on bench. Drive through heels, pause 1s at top extension."],
      ["Pallof Press or Suitcase Hold", "Core Anti-Rotation & Posture", 3, "30s hold/side", "60s", "RPE 7", "Resist rotational pull. Keep shoulders square and hips braced."],
    ],
    c.restMult,
  );
}

function threeDay3(c: Ctx): RoutineDay {
  return day(
    "Day 3: Balance, Stability & Loaded Carries",
    "Single-leg balance to prevent falls, core stability, and functional carries for grip and vitality.",
    [
      ["Bulgarian Split Squat or Step-Up", "Single-Leg Balance & Bone Strain", 3, "8-10 reps/leg", "90s", c.intensity, "Build unilateral hip strength to prevent falls. Keep front foot flat."],
      ["Chest-Supported Row or Face Pulls", "Posture & Rotator Cuff Health", 3, "10-12 reps", "60s", "RPE 7", "Focus on rear delts and mid-traps. Hold peak contraction 1 second."],
      ["Single-Leg Romanian Deadlift", "Balance & Hamstring Capacity", 3, "8-10 reps/leg", "60s", "RPE 7", "Hinge on standing leg, extend trailing leg behind. Protects ankle/hip joints."],
      ["Suitcase Carry (Unilateral)", "Anti-Lateral Flexion Core & Grip", 3, "40s carry/side", "60s", "RPE 8", "Carry heavy dumbbell on one side. Walk tall without dipping sideways."],
      ["Standing Calf Raise & Ankle Mobility", "Ankle Complex & Impact Capacity", 3, "12-15 reps", "45s", "RPE 8", "Full stretch at bottom, strong contraction at top for ankle stability."],
    ],
    c.restMult,
  );
}

function fourDay(c: Ctx): RoutineDay[] {
  const i = c.intensity;
  return [
    day("Day 1: Lower Body - Squat & Bone Density", "Axial loading through squat pattern, glute hypertrophy, ankle stability.", [
      ["Goblet Squat / Barbell Squat", "Bone Density", 4, "6-8 reps", "120s", i, "Drive floor away, chest elevated."],
      ["Reverse Lunges", "Single-Leg Balance", 3, "10 reps/leg", "90s", "RPE 7", "Control landing, press through front midfoot."],
      ["Barbell / Dumbbell Hip Thrust", "Glute Density & Hip Power", 3, "10-12 reps", "90s", "RPE 8", "Pause at top extension."],
      ["Farmer's Walk", "Grip Strength & Core", 3, "45s carry", "60s", "RPE 8", "Stand upright, smooth gait."],
    ], c.restMult),
    day("Day 2: Upper Body - Posture & Press Strength", "Horizontal push/pull balance, scapular retraction, rotator cuff safety.", [
      ["Dumbbell / Barbell Bench Press", "Upper Body Density", 4, "6-8 reps", "90s", i, "Lock shoulder blades into bench."],
      ["Single-Arm Dumbbell Row", "Posture & Scapular Pull", 4, "8-10 reps", "90s", i, "Pull elbow to hip."],
      ["Face Pulls / Band Pull-Aparts", "Rotator Cuff & Shoulder Health", 3, "12-15 reps", "60s", "RPE 7", "Pull band to nose level, squeeze rear delts."],
      ["Plank / Anti-Extension Hold", "Core Bracing", 3, "45s hold", "60s", "RPE 7", "Maintain rib-cage to pelvis alignment."],
    ], c.restMult),
    day("Day 3: Lower Body - Hinge & Spine Density", "Femoral neck loading, hamstring hypertrophy, single-leg balance.", [
      ["Romanian Deadlift (RDL)", "Bone Density (Hip & Lumbar)", 4, "6-8 reps", "120s", i, "Hinge at hips, keep spine locked."],
      ["Step-Ups onto Box/Bench", "Single-Leg Balance & Knee Health", 3, "10 reps/leg", "90s", "RPE 7", "Drive through elevated leg without bouncing off trailing toe."],
      ["Glute Ham Bridge / Curl", "Hamstring Capacity", 3, "10-12 reps", "60s", "RPE 7", "Brace core, contract hamstrings."],
      ["Suitcase Carry", "Anti-Lateral Core & Grip", 3, "40s carry/side", "60s", "RPE 8", "Keep torso completely vertical while walking."],
    ], c.restMult),
    day("Day 4: Upper Body - Vertical Press & Pull Capacity", "Overhead loading for spine health, lat pull, core anti-rotation.", [
      ["Standing Overhead Press", "Spine Support & Shoulder Power", 4, "8-10 reps", "90s", i, "Brace glutes and abs tight."],
      ["Lat Pulldown / Pull-Up", "Posture & Lat Strength", 4, "8-10 reps", "90s", i, "Pull bar to upper sternum."],
      ["Incline Dumbbell Fly / Y-Raise", "Posture & Scapular Range", 3, "12-15 reps", "60s", "RPE 7", "Control eccentric phase."],
      ["Pallof Press", "Core Anti-Rotation", 3, "12 reps/side", "60s", "RPE 7", "Press handles forward without trunk rotation."],
    ], c.restMult),
  ];
}

export function generateRoutine(profile: Pick<Profile, "scheduleDaysPerWeek" | "availableEquipment" | "jointHistory" | "age">, recoveryGoals = ""): RoutineDay[] {
  const days = Math.min(4, Math.max(2, profile.scheduleDaysPerWeek));
  const isOlder = profile.age > 55;
  const c: Ctx = {
    equipment: profile.availableEquipment,
    knee: has(profile.jointHistory, "Knees"),
    back: has(profile.jointHistory, "Lower Back"),
    shoulder: has(profile.jointHistory, "Shoulders"),
    restMult: isOlder || has(recoveryGoals, "CNS") ? 1.5 : 1.0,
    intensity: isOlder ? "RPE 6-7" : "RPE 7-8",
  };
  if (days === 2) return [fullBodyA(c), fullBodyB(c)];
  if (days === 3) {
    return [
      { ...fullBodyA(c), dayName: "Day 1: Spine & Hip Strength + Push", focusSummary: "Squat foundation for bone strength, upper body pushing, and posture support." },
      { ...fullBodyB(c), dayName: "Day 2: Hips, Grip & Lower Back", focusSummary: "Hip hinge movements to build hip bone density, upper back posture, and strong grip." },
      threeDay3(c),
    ];
  }
  return fourDay(c);
}

/** The day after the most recently logged one, wrapping around; day 1 when nothing matches. */
export function nextDayIndex(routine: RoutineDay[], lastLoggedTitle: string | undefined): number {
  if (!lastLoggedTitle || routine.length === 0) return 0;
  const i = routine.findIndex((d) => d.dayName === lastLoggedTitle);
  return i < 0 ? 0 : (i + 1) % routine.length;
}
