import { doc, getDoc, setDoc } from "firebase/firestore";
import { requireDb } from "../firebase";
import type { Profile } from "./types";

const ref = (uid: string) => doc(requireDb(), "users", uid, "profile", "main");

export async function fetchProfile(uid: string): Promise<Profile | null> {
  const snap = await getDoc(ref(uid));
  if (!snap.exists()) return null;
  const d = snap.data();
  return {
    id: num(d.id, 1),
    age: num(d.age, 45),
    strengthLevel: str(d.strengthLevel, "Intermediate"),
    availableEquipment: str(d.availableEquipment, "Dumbbells & Kettlebells"),
    scheduleDaysPerWeek: num(d.scheduleDaysPerWeek, 3),
    jointHistory: str(d.jointHistory, "None"),
    fitnessGoals: str(d.fitnessGoals, ""),
    focusAreas: str(d.focusAreas, ""),
    targetRpeRange: str(d.targetRpeRange, "7-8"),
    updatedAt: num(d.updatedAt, Date.now()),
  };
}

/** Writes exactly the fields firestore.rules allows, with whole numbers where the rules want ints. */
export async function saveProfile(uid: string, p: Profile): Promise<void> {
  const data: Profile = {
    id: Math.trunc(p.id),
    age: Math.trunc(p.age),
    strengthLevel: p.strengthLevel,
    availableEquipment: p.availableEquipment,
    scheduleDaysPerWeek: Math.trunc(p.scheduleDaysPerWeek),
    jointHistory: p.jointHistory,
    fitnessGoals: p.fitnessGoals,
    focusAreas: p.focusAreas,
    targetRpeRange: p.targetRpeRange,
    updatedAt: Date.now(),
  };
  await setDoc(ref(uid), data);
}

function num(v: unknown, fallback: number): number {
  return typeof v === "number" && Number.isFinite(v) ? v : fallback;
}
function str(v: unknown, fallback: string): string {
  return typeof v === "string" ? v : fallback;
}
