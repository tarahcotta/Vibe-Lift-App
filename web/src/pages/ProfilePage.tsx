import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { useStore } from "../store";
import { DAYS_OPTIONS, EQUIPMENT_OPTIONS, GOAL_OPTIONS, JOINT_OPTIONS, STRENGTH_LEVELS, type Profile } from "../data/types";

const split = (s: string) => s.split(",").map((x) => x.trim()).filter((x) => x && x !== "None");

export function ProfilePage({ firstRun = false }: { firstRun?: boolean }) {
  const { profile, updateProfile, signOut } = useStore();
  const navigate = useNavigate();
  // First run starts empty on purpose: no pre-selected answers (same decision as the Android onboarding).
  const [age, setAge] = useState(profile ? String(profile.age) : "");
  const [level, setLevel] = useState(profile?.strengthLevel ?? "");
  const [equipment, setEquipment] = useState(profile?.availableEquipment ?? "");
  const [days, setDays] = useState<number | null>(profile?.scheduleDaysPerWeek ?? null);
  const [joints, setJoints] = useState<Set<string>>(new Set(profile ? split(profile.jointHistory) : []));
  const [noJoints, setNoJoints] = useState(profile?.jointHistory.trim() === "None");
  const [goals, setGoals] = useState<Set<string>>(new Set(profile ? split(profile.fitnessGoals) : []));
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [saved, setSaved] = useState(false);

  const ageNum = Number(age);
  const missing = [
    !(Number.isInteger(ageNum) && ageNum >= 18 && ageNum <= 100) && "your age (18 to 100)",
    !level && "your experience level",
    !equipment && "your equipment",
    !days && "how many days a week",
    joints.size === 0 && !noJoints && "any joints to protect (or none)",
    goals.size === 0 && "at least one goal",
  ].filter(Boolean) as string[];

  function toggle(set: Set<string>, value: string, update: (s: Set<string>) => void) {
    const next = new Set(set);
    if (next.has(value)) next.delete(value);
    else next.add(value);
    update(next);
  }

  async function submit(e: FormEvent) {
    e.preventDefault();
    if (missing.length) {
      setError(`Still needed: ${missing.join(", ")}.`);
      return;
    }
    setBusy(true);
    setError(null);
    const goalList = [...goals].join(", ");
    const next: Profile = {
      id: profile?.id ?? 1,
      age: ageNum,
      strengthLevel: level,
      availableEquipment: equipment,
      scheduleDaysPerWeek: days!,
      jointHistory: noJoints ? "None" : [...joints].join(", "),
      fitnessGoals: goalList,
      focusAreas: goalList, // Android writes the same goal list to both fields.
      targetRpeRange: profile?.targetRpeRange ?? "7-8",
      updatedAt: Date.now(),
    };
    try {
      await updateProfile(next);
      setSaved(true);
      if (!firstRun) navigate("/plan");
    } catch (err) {
      setError(err instanceof Error ? `Couldn't save: ${err.message}` : "Couldn't save. Try again.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className={firstRun ? "page" : undefined} id={firstRun ? "main" : undefined}>
      <header className="page-head">
        <h1 className="h1">{firstRun ? "Let's build your plan" : "Edit your profile"}</h1>
        <p className="muted">
          {firstRun
            ? "Six quick answers. Your plan is built from them, and you can change them any time."
            : "Changes rebuild your plan here and on your phone the next time it syncs."}
        </p>
      </header>

      <form className="stack-lg profile-form" onSubmit={submit}>
        <label className="field narrow-field">
          <span>Age</span>
          <input inputMode="numeric" pattern="[0-9]*" value={age} onChange={(e) => setAge(e.target.value.replace(/\D/g, ""))} />
        </label>

        <fieldset className="choice-group">
          <legend>Experience level</legend>
          <div className="chips">
            {STRENGTH_LEVELS.map((l) => (
              <label key={l} className="chip">
                <input type="radio" name="level" checked={level === l} onChange={() => setLevel(l)} />
                <span>{l}</span>
              </label>
            ))}
          </div>
        </fieldset>

        <fieldset className="choice-group">
          <legend>Equipment you can use</legend>
          <div className="chips">
            {EQUIPMENT_OPTIONS.map((l) => (
              <label key={l} className="chip">
                <input type="radio" name="equipment" checked={equipment === l} onChange={() => setEquipment(l)} />
                <span>{l}</span>
              </label>
            ))}
          </div>
        </fieldset>

        <fieldset className="choice-group">
          <legend>Workouts per week</legend>
          <div className="chips">
            {DAYS_OPTIONS.map((d) => (
              <label key={d} className="chip">
                <input type="radio" name="days" checked={days === d} onChange={() => setDays(d)} />
                <span>{d} days</span>
              </label>
            ))}
          </div>
          {days === 5 && <p className="hint">Plans top out at 4 training days. Use the 5th for walking or mobility.</p>}
        </fieldset>

        <fieldset className="choice-group">
          <legend>Joints to protect</legend>
          <div className="chips">
            {JOINT_OPTIONS.map((j) => (
              <label key={j} className="chip">
                <input
                  type="checkbox"
                  checked={joints.has(j)}
                  onChange={() => {
                    setNoJoints(false);
                    toggle(joints, j, setJoints);
                  }}
                />
                <span>{j}</span>
              </label>
            ))}
            <label className="chip">
              <input
                type="checkbox"
                checked={noJoints}
                onChange={(e) => {
                  setNoJoints(e.target.checked);
                  if (e.target.checked) setJoints(new Set());
                }}
              />
              <span>None</span>
            </label>
          </div>
        </fieldset>

        <fieldset className="choice-group">
          <legend>Goals</legend>
          <div className="chips">
            {GOAL_OPTIONS.map((g) => (
              <label key={g} className="chip">
                <input type="checkbox" checked={goals.has(g)} onChange={() => toggle(goals, g, setGoals)} />
                <span>{g}</span>
              </label>
            ))}
          </div>
        </fieldset>

        <div aria-live="polite">
          {error && <p className="error">{error}</p>}
          {saved && !firstRun && <p className="success">Saved.</p>}
        </div>
        <div className="row">
          <button className="btn primary" disabled={busy}>{busy ? "Saving…" : firstRun ? "Build my plan" : "Save changes"}</button>
          {firstRun ? (
            <button type="button" className="btn ghost" onClick={() => void signOut()}>Sign out</button>
          ) : (
            <button type="button" className="btn ghost" onClick={() => navigate(-1)}>Cancel</button>
          )}
        </div>
      </form>
    </main>
  );
}
