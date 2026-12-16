import { collection, deleteDoc, doc, getDocs, setDoc } from "firebase/firestore";
import { requireDb } from "../firebase";
import type { LoggedSet, Session } from "./types";

const col = (uid: string) => collection(requireDb(), "users", uid, "sessions");

export async function fetchSessions(uid: string): Promise<Session[]> {
  const snap = await getDocs(col(uid));
  const list = snap.docs.map((d) => ({ ...parseSession(d.data()), docId: d.id }));
  return list.sort((a, b) => b.dateTimestamp - a.dateTimestamp);
}

export function parseSession(d: Record<string, unknown>): Session {
  const id = asNum(d.id, 0);
  const rawSets = Array.isArray(d.sets) ? d.sets : [];
  const sets: LoggedSet[] = rawSets
    .filter((s): s is Record<string, unknown> => typeof s === "object" && s !== null)
    .map((s, i) => ({
      id: asNum(s.id, 0),
      sessionId: asNum(s.sessionId, id),
      exerciseName: typeof s.exerciseName === "string" ? s.exerciseName : "Exercise",
      setNumber: asNum(s.setNumber, i + 1),
      weightLbs: asNum(s.weightLbs, 0),
      repsCompleted: asNum(s.repsCompleted, 0),
      rpeActual: asNum(s.rpeActual, 0),
      jointFeel: typeof s.jointFeel === "string" ? s.jointFeel : "Comfortable",
    }));
  return {
    id,
    routineDayTitle: typeof d.routineDayTitle === "string" ? d.routineDayTitle : "Workout",
    dateTimestamp: asNum(d.dateTimestamp, 0),
    totalVolumeLbs: asNum(d.totalVolumeLbs, 0),
    totalSetsCompleted: asNum(d.totalSetsCompleted, sets.length),
    overallFeel: typeof d.overallFeel === "string" ? d.overallFeel : "",
    notes: typeof d.notes === "string" ? d.notes : "",
    durationSeconds: asNum(d.durationSeconds, 0),
    sets,
  };
}

export interface NewSet {
  exerciseName: string;
  weightLbs: number;
  repsCompleted: number;
  rpeActual: number;
  jointFeel: string;
}

/**
 * Builds a session the same way Android does. The id is the start time in millis: Android
 * uses its Room row id (small numbers), so the two never collide, and Android restores
 * web sessions into Room with this id when it pulls from the cloud.
 */
export function buildSession(input: {
  routineDayTitle: string;
  startedAt: number;
  finishedAt: number;
  overallFeel: string;
  notes: string;
  sets: NewSet[];
}): Session {
  const id = Math.trunc(input.startedAt);
  const perExercise = new Map<string, number>();
  const sets: LoggedSet[] = input.sets.map((s, i) => {
    const n = (perExercise.get(s.exerciseName) ?? 0) + 1;
    perExercise.set(s.exerciseName, n);
    return {
      id: i + 1,
      sessionId: id,
      exerciseName: s.exerciseName,
      setNumber: n,
      weightLbs: Math.max(0, s.weightLbs),
      repsCompleted: Math.trunc(Math.min(1000, Math.max(0, s.repsCompleted))),
      rpeActual: Math.trunc(Math.min(10, Math.max(0, s.rpeActual))),
      jointFeel: s.jointFeel,
    };
  });
  return {
    id,
    routineDayTitle: input.routineDayTitle.slice(0, 200),
    dateTimestamp: id,
    totalVolumeLbs: sets.reduce((t, s) => t + s.weightLbs * s.repsCompleted, 0),
    totalSetsCompleted: sets.length,
    overallFeel: input.overallFeel,
    notes: input.notes.slice(0, 5000),
    durationSeconds: Math.trunc(Math.max(0, (input.finishedAt - input.startedAt) / 1000)),
    sets,
  };
}

export const docIdOf = (s: Session) => s.docId ?? String(s.id !== 0 ? s.id : s.dateTimestamp);

/** Writes only the fields firestore.rules allows (docId is the key, not a field). */
export async function saveSession(uid: string, s: Session): Promise<void> {
  const { docId: _ignored, ...data } = s;
  await setDoc(doc(col(uid), docIdOf(s)), data);
}

export async function deleteSession(uid: string, s: Session): Promise<void> {
  await deleteDoc(doc(col(uid), docIdOf(s)));
}

function asNum(v: unknown, fallback: number): number {
  return typeof v === "number" && Number.isFinite(v) ? v : fallback;
}
