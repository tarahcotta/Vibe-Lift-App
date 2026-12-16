import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { onAuthStateChanged, signOut as fbSignOut, type User } from "firebase/auth";
import { requireAuth } from "./firebase";
import { fetchProfile, saveProfile } from "./data/profileStore";
import { fetchSessions, saveSession, deleteSession } from "./data/sessionStore";
import { generateRoutine } from "./data/routineGenerator";
import type { Profile, RoutineDay, Session } from "./data/types";

type Load = "loading" | "ready" | "error";

interface Store {
  user: User | null | undefined; // undefined while Firebase restores the session
  profile: Profile | null;
  sessions: Session[];
  routine: RoutineDay[];
  status: Load;
  error: string | null;
  refresh: () => Promise<void>;
  updateProfile: (p: Profile) => Promise<void>;
  addSession: (s: Session) => Promise<void>;
  removeSession: (s: Session) => Promise<void>;
  signOut: () => Promise<void>;
}

const Ctx = createContext<Store | null>(null);

export function StoreProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null | undefined>(undefined);
  const [profile, setProfile] = useState<Profile | null>(null);
  const [sessions, setSessions] = useState<Session[]>([]);
  const [status, setStatus] = useState<Load>("loading");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => onAuthStateChanged(requireAuth(), setUser), []);

  const refresh = useCallback(async () => {
    if (!user) return;
    setStatus("loading");
    setError(null);
    try {
      const [p, s] = await Promise.all([fetchProfile(user.uid), fetchSessions(user.uid)]);
      setProfile(p);
      setSessions(s);
      setStatus("ready");
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
      setStatus("error");
    }
  }, [user]);

  useEffect(() => {
    if (user) void refresh();
    else {
      setProfile(null);
      setSessions([]);
      setStatus(user === null ? "ready" : "loading");
    }
  }, [user, refresh]);

  const value = useMemo<Store>(
    () => ({
      user,
      profile,
      sessions,
      routine: profile ? generateRoutine(profile) : [],
      status,
      error,
      refresh,
      updateProfile: async (p) => {
        if (!user) return;
        await saveProfile(user.uid, p);
        setProfile({ ...p, updatedAt: Date.now() });
      },
      addSession: async (s) => {
        if (!user) return;
        await saveSession(user.uid, s);
        setSessions((list) => [s, ...list.filter((x) => x.id !== s.id)].sort((a, b) => b.dateTimestamp - a.dateTimestamp));
      },
      removeSession: async (s) => {
        if (!user) return;
        await deleteSession(user.uid, s);
        setSessions((list) => list.filter((x) => x !== s));
      },
      signOut: () => fbSignOut(requireAuth()),
    }),
    [user, profile, sessions, status, error, refresh],
  );

  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}

export function useStore(): Store {
  const v = useContext(Ctx);
  if (!v) throw new Error("useStore outside StoreProvider");
  return v;
}
