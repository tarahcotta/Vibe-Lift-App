// Mirrors the Firestore shapes written by the Android app (FirestoreSyncManager.kt)
// and enforced by firestore.rules. Field names and types must not drift: the rules
// reject any extra field, and integer fields must be whole numbers.

export interface Profile {
  id: number; // always 1 (single local profile on Android)
  age: number;
  strengthLevel: string; // Beginner | Intermediate | Advanced
  availableEquipment: string; // Bodyweight & Bands | Dumbbells & Kettlebells | Full Barbell Gym
  scheduleDaysPerWeek: number; // 2-5 picked; routine uses 2-4
  jointHistory: string; // comma separated, or "None"
  fitnessGoals: string; // comma separated
  focusAreas: string; // comma separated
  targetRpeRange: string;
  updatedAt: number; // epoch millis
}

export interface LoggedSet {
  id: number;
  sessionId: number;
  exerciseName: string;
  setNumber: number;
  weightLbs: number;
  repsCompleted: number;
  rpeActual: number; // 0-10
  jointFeel: string; // Comfortable | Mild Tension | Joint Strain
}

export interface Session {
  id: number;
  routineDayTitle: string;
  dateTimestamp: number;
  totalVolumeLbs: number;
  totalSetsCompleted: number;
  overallFeel: string;
  notes: string;
  durationSeconds: number;
  sets: LoggedSet[];
  /** Firestore document id. Not a field in the document; Android uses the id, or the timestamp when the id is 0. */
  docId?: string;
}

export interface RoutineDay {
  title: string;
  dayName: string;
  focusSummary: string;
  exercises: RoutineExercise[];
}

export interface RoutineExercise {
  exerciseName: string;
  primaryGoal: string;
  sets: number;
  repRange: string;
  restPeriod: string;
  rpe: string;
  coachingCues: string;
  orderIndex: number;
}

export const STRENGTH_LEVELS = ["Beginner", "Intermediate", "Advanced"] as const;
export const EQUIPMENT_OPTIONS = ["Bodyweight & Bands", "Dumbbells & Kettlebells", "Full Barbell Gym"] as const;
export const JOINT_OPTIONS = ["Knees", "Lower Back", "Shoulders", "Wrists/Grip"] as const;
export const GOAL_OPTIONS = [
  "Bone Strength (Spine & Hips)",
  "Joint Comfort & Mobility",
  "Posture & Core Stability",
  "Energy & Metabolic Health",
  "Lean Muscle & Strength",
  "Balance & Fall Prevention",
] as const;
export const DAYS_OPTIONS = [2, 3, 4, 5] as const;
export const FEEL_OPTIONS = ["Strong & Energized", "Challenging but Good", "Joint Discomfort / Scaled"] as const;
export const JOINT_FEEL_OPTIONS = ["Comfortable", "Mild Tension", "Joint Strain"] as const;
